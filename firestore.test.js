const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function buildResumePayload(uid, now) {
  return {
    userId: uid,
    fullName: "Ana Clara Souza",
    cityState: "São Paulo - SP",
    neighborhood: "Vila Mariana",
    phone: "(11) 99999-1234",
    email: "ana.clara@email.com",
    linkedinUrl: "",
    targetRole: "Jovem Aprendiz Administrativo",
    objective: "Atuar como Jovem Aprendiz na área administrativa, contribuindo com organização e vontade de aprender.",
    educationLevel: "Ensino Médio Completo",
    institution: "E.E. Prof. Carlos Silva",
    graduationYear: "2025",
    projectsText: "Organização da feira de ciências escolar e monitoria de matemática.",
    coursesText: "Pacote Office Básico - Fundação Bradesco (20h)",
    skills: ["Comunicação", "Organização", "Excel Básico"],
    languagesText: "Inglês Básico",
    createdAt: now,
    updatedAt: now,
  };
}

test("Unauthenticated user cannot read or write any user subcollection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection(`users/${ALICE_UID}/resumes`).get());
  await assertFails(
    unauthDb.doc(`users/${ALICE_UID}/resumes/primary`).set(buildResumePayload(ALICE_UID, past))
  );
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/applications`).get());
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/interviewNotes`).get());
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/prepChecklist`).get());
});

test("Authenticated owner can create, update, and read Resume without id field", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/resumes/primary`).set(buildResumePayload(ALICE_UID, created))
  );

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/resumes/primary`).update({
      targetRole: "Estágio Administrativo",
      skills: ["Comunicação", "Organização", "Excel Básico", "Canva"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/resumes`).get());

  // Reject ghost field / @DocumentId 'id' leakage
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/resumes/secondary`).set({
      ...buildResumePayload(ALICE_UID, created),
      id: "secondary",
    })
  );

  // Reject immutable createdAt overwrite
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/resumes/primary`).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/resumes/future_doc`).set(
      buildResumePayload(ALICE_UID, new Date(Date.now() + 60000))
    )
  );
});

test("Cross-user access is denied across all collections", async () => {
  const past = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.doc(`users/${BOB_UID}/resumes/primary`).set(buildResumePayload(BOB_UID, past));
    await db.doc(`users/${BOB_UID}/applications/app_1`).set({
      userId: BOB_UID,
      company: "Banco do Brasil",
      roleTitle: "Jovem Aprendiz",
      programType: "JOVEM_APRENDIZ",
      platform: "CIEE",
      status: "ENVIADO",
      notes: "Enviado pelo portal",
      createdAt: past,
      updatedAt: past,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.doc(`users/${BOB_UID}/resumes/primary`).get());
  await assertFails(aliceDb.collection(`users/${BOB_UID}/applications`).get());
  await assertFails(
    aliceDb.doc(`users/${BOB_UID}/applications/app_1`).update({
      status: "ENTREVISTA",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("JobApplication, InterviewNote, and PrepChecklistItem lifecycle & validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 10000);

  // Valid JobApplication create & partial update
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/applications/app_1`).set({
      userId: ALICE_UID,
      company: "Magazine Luiza",
      roleTitle: "Jovem Aprendiz Atendimento",
      programType: "JOVEM_APRENDIZ",
      platform: "Gupy",
      status: "PESQUISANDO",
      notes: "Vaga perto de casa",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/applications/app_1`).update({
      status: "ENVIADO",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Invalid enum must fail
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/applications/app_2`).set({
      userId: ALICE_UID,
      company: "Empresa X",
      roleTitle: "Aprendiz",
      programType: "INVALID_PROGRAM",
      platform: "Nube",
      status: "PESQUISANDO",
      notes: "",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Valid InterviewNote
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/interviewNotes/q_about_you`).set({
      userId: ALICE_UID,
      questionKey: "q_about_you",
      answerDraft: "Sou estudante do ensino médio, organizado e participo do grêmio.",
      practiced: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Valid PrepChecklistItem
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/prepChecklist/chk_company`).set({
      userId: ALICE_UID,
      checklistKey: "chk_company",
      completed: true,
      createdAt: past,
      updatedAt: past,
    })
  );
});
