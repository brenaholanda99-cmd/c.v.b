package com.example.data.catalog

data class ObjectiveTemplate(
  val area: String,
  val targetRole: String,
  val objectiveText: String,
)

data class ProjectExample(
  val title: String,
  val description: String,
)

data class JobPortal(
  val name: String,
  val badge: String,
  val description: String,
  val url: String,
  val isCourses: Boolean = false,
)

data class BrazilianProgramGuide(
  val title: String,
  val lawOrBadge: String,
  val ageAndTarget: String,
  val highlights: List<String>,
)

data class InterviewQuestion(
  val key: String,
  val category: String,
  val question: String,
  val whatRecruitersLookFor: String,
  val goldenTip: String,
  val sampleAnswer: String,
)

data class InterviewTipCard(
  val phase: String,
  val title: String,
  val bullets: List<String>,
)

data class ChecklistPrompt(
  val key: String,
  val title: String,
  val subtitle: String,
)

object BrazilianCareerCatalog {

  val educationOptions = listOf(
    "Ensino Médio — Cursando",
    "Ensino Médio — Completo",
    "Ensino Técnico — Cursando",
    "Ensino Técnico — Completo",
    "Ensino Superior — Cursando",
  )

  val objectiveTemplates = listOf(
    ObjectiveTemplate(
      area = "Jovem Aprendiz",
      targetRole = "Jovem Aprendiz Administrativo",
      objectiveText = "Atuar como Jovem Aprendiz na área administrativa, contribuindo com organização, agilidade e dedicação enquanto desenvolvo minhas primeiras competências profissionais.",
    ),
    ObjectiveTemplate(
      area = "Estágio Administrativo",
      targetRole = "Estagiário(a) Administrativo / Escritório",
      objectiveText = "Conquistar uma oportunidade de estágio para aplicar conhecimentos escolares/acadêmicos em rotinas administrativas, apoio ao atendimento e organização de documentos.",
    ),
    ObjectiveTemplate(
      area = "Atendimento ao Cliente",
      targetRole = "Atendente / Auxiliar de Atendimento",
      objectiveText = "Integrar a equipe de atendimento ao cliente, utilizando comunicação clara, empatia e foco em resolver dúvidas com cordialidade e agilidade.",
    ),
    ObjectiveTemplate(
      area = "Vendas e Varejo",
      targetRole = "Auxiliar de Loja / Vendas",
      objectiveText = "Iniciar minha trajetória profissional no varejo, apoiando na organização de loja, reposição de mercadorias e atendimento acolhedor aos clientes.",
    ),
    ObjectiveTemplate(
      area = "Tecnologia e TI",
      targetRole = "Estágio / Aprendiz em Tecnologia e Suporte",
      objectiveText = "Atuar na área de Tecnologia e Suporte, contribuindo com facilidade para aprender novas ferramentas digitais, apoio técnico e resolução lógica de problemas.",
    ),
    ObjectiveTemplate(
      area = "Logística e Operações",
      targetRole = "Auxiliar de Logística / Estoque (1º Emprego)",
      objectiveText = "Atuar como primeiro emprego na área de logística e estoque, colaborando com conferência, organização de materiais e trabalho em equipe com pontualidade.",
    ),
  )

  val projectExamples = listOf(
    ProjectExample(
      title = "Projeto Escolar / Feira de Ciências",
      description = "Feira de Ciências Escolar (2024): Liderei a organização da apresentação em equipe de 4 pessoas, criei os slides no Canva e apresentei o projeto para visitantes.",
    ),
    ProjectExample(
      title = "Grêmio ou Representante de Turma",
      description = "Representante de Turma / Grêmio Estudantil: Atuei na comunicação entre alunos e coordenação, organizando cronogramas e eventos escolares.",
    ),
    ProjectExample(
      title = "Voluntariado / Ação Comunitária",
      description = "Voluntário em Campanha Solidária: Apoiei na arrecadação, triagem e organização de cestas básicas e atendimento às famílias do bairro.",
    ),
    ProjectExample(
      title = "Apoio em Negócio Familiar",
      description = "Apoio em Comércio Familiar: Auxiliei no atendimento via WhatsApp, organização do estoque e controle simples de pedidos e entregas.",
    ),
  )

  val suggestedSkills = listOf(
    "Comunicação Clara",
    "Organização",
    "Trabalho em Equipe",
    "Pacote Office Básico",
    "Excel Básico",
    "Google Workspace",
    "Atendimento ao Público",
    "Pontualidade",
    "Proatividade",
    "Canva / Design Básico",
    "Digitação Ágil",
    "Vontade de Aprender",
    "Redes Sociais",
    "Resolução de Problemas",
  )

  val portals = listOf(
    JobPortal(
      name = "CIEE",
      badge = "Estágio e Aprendiz",
      description = "Um dos maiores centros de integração do Brasil para vagas de Jovem Aprendiz e Estágio.",
      url = "https://portal.ciee.org.br/",
    ),
    JobPortal(
      name = "Nube",
      badge = "Estágio e Aprendiz",
      description = "Milhares de vagas em todo o país para estudantes do Ensino Médio, Técnico e Superior.",
      url = "https://www.nube.com.br/",
    ),
    JobPortal(
      name = "Gupy",
      badge = "Grandes Empresas",
      description = "Portal usado pelas maiores redes de varejo, bancos e indústrias do Brasil.",
      url = "https://portal.gupy.io/",
    ),
    JobPortal(
      name = "Vagas.com",
      badge = "1º Emprego",
      description = "Busque filtrando por 'Jovem Aprendiz', 'Estágio' ou 'Sem experiência'.",
      url = "https://www.vagas.com.br/",
    ),
    JobPortal(
      name = "InfoJobs",
      badge = "Operacional e Loja",
      description = "Forte presença em vagas de atendimento, auxiliar administrativo e comércio.",
      url = "https://www.infojobs.com.br/",
    ),
    JobPortal(
      name = "Emprega Brasil (Gov)",
      badge = "SINE Oficial",
      description = "Portal público oficial do Ministério do Trabalho com vagas presenciais via SINE.",
      url = "https://empregabrasil.mte.gov.br/",
    ),
    JobPortal(
      name = "Senac (Cursos Gratuitos - PSG)",
      badge = "Cursos Grátis",
      description = "Programa Senac de Gratuidade com cursos livres e técnicos com certificado nacional (selecione seu estado no site).",
      url = "https://www.senac.br/",
      isCourses = true,
    ),
    JobPortal(
      name = "Escola Virtual Bradesco",
      badge = "Cursos Grátis",
      description = "Cursos gratuitos com certificado (Excel, Word, Comunicação, Finanças) para pôr no CV.",
      url = "https://www.ev.org.br/",
      isCourses = true,
    ),
    JobPortal(
      name = "Sebrae Cursos",
      badge = "Cursos Grátis",
      description = "Cursos gratuitos online sobre atendimento ao cliente, vendas e empreendedorismo.",
      url = "https://sebrae.com.br/sites/PortalSebrae/cursosonline",
      isCourses = true,
    ),
  )

  val programGuides = listOf(
    BrazilianProgramGuide(
      title = "Jovem Aprendiz",
      lawOrBadge = "Lei 10.097/2000",
      ageAndTarget = "14 a 24 anos • Cursando ou concluído Ensino Fundamental/Médio",
      highlights = listOf(
        "Carteira assinada (CLT), FGTS, férias e 13º salário.",
        "Jornada reduzida de 4h a 6h/dia para não atrapalhar os estudos.",
        "Inclui curso de capacitação teórica gratuito pago pela empresa.",
      ),
    ),
    BrazilianProgramGuide(
      title = "Estágio",
      lawOrBadge = "Lei 11.788/2008",
      ageAndTarget = "A partir de 16 anos • Matrícula ativa em Ensino Médio, Técnico ou Faculdade",
      highlights = listOf(
        "Bolsa-auxílio + auxílio-transporte obrigatórios em estágio não obrigatório.",
        "Carga horária máxima de 6 horas por dia (30h semanais).",
        "Recesso remunerado de 30 dias a cada 12 meses.",
      ),
    ),
    BrazilianProgramGuide(
      title = "Primeiro Emprego CLT",
      lawOrBadge = "Vagas Júnior / Auxiliar",
      ageAndTarget = "A partir de 18 anos • Vagas de entrada sem exigência de experiência",
      highlights = listOf(
        "Procure termos como 'Auxiliar', 'Assistente Júnior', 'Atendente' ou 'Operador'.",
        "Valorize cursos gratuitos recentes e pontualidade na entrevista.",
        "Tenha Carteira de Trabalho Digital (app oficial Gov.br) ativa.",
      ),
    ),
  )

  val interviewQuestions = listOf(
    InterviewQuestion(
      key = "q_about_you",
      category = "Abertura",
      question = "Fale um pouco sobre você.",
      whatRecruitersLookFor = "Clareza na comunicação, postura positiva e resumo rápido de quem você é e o que busca.",
      goldenTip = "Use a fórmula Presente + Experiência Escolar/Cursos + Futuro em até 60 segundos. Não conte toda a sua vida pessoal.",
      sampleAnswer = "Olá! Tenho 18 anos, concluí o Ensino Médio recentemente e hoje estou fazendo cursos gratuitos de Excel e atendimento ao cliente. Na escola sempre participei da organização dos trabalhos em grupo, o que me ensinou a ter responsabilidade com prazos. Estou buscando minha primeira oportunidade como Jovem Aprendiz para aprender na prática e contribuir com a rotina da equipe.",
    ),
    InterviewQuestion(
      key = "q_no_experience",
      category = "Sem Experiência",
      question = "Você ainda não tem experiência profissional. Por que devemos te contratar?",
      whatRecruitersLookFor = "Atitude, vontade real de aprender e capacidade de conectar projetos escolares ou pessoais com o trabalho.",
      goldenTip = "Transforme 'falta de experiência' em vantagem: você chega sem vícios, aprende rápido e tem muita energia para crescer.",
      sampleAnswer = "Embora eu ainda não tenha carteira assinada, desenvolvi muita disciplina e organização nos projetos escolares e no apoio voluntário que fiz no meu bairro. Por ser minha primeira oportunidade, tenho total dedicação para aprender do jeito que a empresa trabalha e crescer junto com o time.",
    ),
    InterviewQuestion(
      key = "q_why_company",
      category = "Motivação",
      question = "Por que você quer trabalhar nesta empresa?",
      whatRecruitersLookFor = "Se você pesquisou o básico sobre a empresa ou só disparou currículo no escuro.",
      goldenTip = "Antes da entrevista, olhe o site ou Instagram da empresa e cite algo específico: valores, produtos ou atendimento.",
      sampleAnswer = "Pesquisei sobre a empresa e admirei muito como vocês investem na formação de jovens talentos e no atendimento próximo ao cliente. Acredito que começar minha carreira aqui vai me dar uma base sólida enquanto contribuo com minha organização e disposição.",
    ),
    InterviewQuestion(
      key = "q_weakness",
      category = "Autoconhecimento",
      question = "Qual é o seu maior ponto a melhorar (ou defeito)?",
      whatRecruitersLookFor = "Maturidade e honestidade, além de ver o que você já faz para melhorar.",
      goldenTip = "Nunca diga 'sou perfeccionista demais'. Escolha algo real que não impeça a vaga e conte como está resolvendo.",
      sampleAnswer = "Às vezes fico um pouco ansioso quando recebo várias tarefas ao mesmo tempo. Para melhorar isso, comecei a usar uma lista de prioridades no caderno e no celular, dividindo o que é urgente primeiro. Isso já me ajudou muito nos prazos da escola.",
    ),
    InterviewQuestion(
      key = "q_teamwork",
      category = "Comportamento",
      question = "Como você lida com trabalho em equipe ou conflitos?",
      whatRecruitersLookFor = "Respeito, escuta ativa e capacidade de colaborar sem gerar atritos.",
      goldenTip = "Dê um exemplo real de trabalho em grupo da escola, esporte ou projeto comunitário.",
      sampleAnswer = "Gosto muito de trabalhar em equipe porque cada pessoa traz uma habilidade diferente. Em um trabalho escolar grande, houve discordância sobre quem faria cada parte; sugeri listarmos os pontos fortes de cada colega e dividimos as tarefas de forma justa, e entregamos antes do prazo.",
    ),
    InterviewQuestion(
      key = "q_future",
      category = "Objetivos",
      question = "Onde você se vê nos próximos 2 anos?",
      whatRecruitersLookFor = "Vontade de continuar estudando e compromisso mínimo com a oportunidade.",
      goldenTip = "Mostre que você quer aprender a função atual, fazer uma boa entrega e continuar se qualificando (curso técnico ou faculdade).",
      sampleAnswer = "Nos próximos 2 anos quero estar dominando bem as rotinas da área onde eu começar, talvez já efetivado ou avançando para novos desafios aqui dentro, além de estar cursando um técnico ou graduação alinhado com a área.",
    ),
    InterviewQuestion(
      key = "q_pressure",
      category = "Rotina",
      question = "O que você faz quando não sabe realizar uma tarefa?",
      whatRecruitersLookFor = "Iniciativa, humildade para perguntar e cuidado para não errar por teimosia.",
      goldenTip = "Mostre equilíbrio: primeiro tenta entender as instruções, anota as dúvidas e pede orientação com educação.",
      sampleAnswer = "Primeiro eu releio as instruções com calma para ver se deixei algo passar. Se a dúvida continuar, anoto exatamente o que não entendi e pergunto para o gestor ou colega responsável antes de fazer errado, anotando a explicação para não precisar perguntar duas vezes.",
    ),
    InterviewQuestion(
      key = "q_questions_for_us",
      category = "Encerramento",
      question = "Você tem alguma pergunta para nós?",
      whatRecruitersLookFor = "Interesse genuíno pela vaga e proatividade.",
      goldenTip = "Nunca responda apenas 'Não, nenhuma'. Pergunte sobre a rotina, aprendizado ou próximos passos!",
      sampleAnswer = "Sim! Gostaria de saber como costuma ser a rotina de um jovem nos primeiros meses aqui e quais habilidades vocês mais valorizam em quem está começando.",
    ),
  )

  val interviewTips = listOf(
    InterviewTipCard(
      phase = "Antes",
      title = "Preparação que passa confiança",
      bullets = listOf(
        "Pesquise o ramo da empresa, o endereço exato ou o link da chamada de vídeo.",
        "Chegue 10 a 15 minutos antes (no online, entre 5 min antes com câmera e microfone testados).",
        "Vista roupa limpa, discreta e confortável (camisa ou camiseta sem estampas chamativas).",
      ),
    ),
    InterviewTipCard(
      phase = "Durante",
      title = "Postura e comunicação clara",
      bullets = listOf(
        "Cumprimente com sorriso, olhe nos olhos (ou para a câmera) e mantenha celular no silencioso.",
        "Fale com calma, sem gírias excessivas, e valorize seus cursos e projetos escolares.",
        "Se ficar nervoso, respire fundo — recrutadores sabem que é sua primeira entrevista.",
      ),
    ),
    InterviewTipCard(
      phase = "Depois",
      title = "Finalização e alerta anti-golpe",
      bullets = listOf(
        "Agradeça pelo tempo no fim da conversa e pergunte qual é o prazo de retorno.",
        "ALERTA BRASIL: Nenhuma empresa séria cobra taxa para exame admissional, uniforme ou curso obrigatório para contratar!",
      ),
    ),
  )

  val checklistPrompts = listOf(
    ChecklistPrompt("chk_company", "Pesquisei o básico sobre a empresa", "Site, redes sociais e o que a empresa faz."),
    ChecklistPrompt("chk_resume", "Revisei meu currículo e dados de contato", "Telefone com WhatsApp e e-mail sem erros."),
    ChecklistPrompt("chk_docs", "Separei documentos básicos", "RG, CPF e Carteira de Trabalho Digital (app Gov.br) ativa."),
    ChecklistPrompt("chk_tech", "Testei câmera, áudio e internet (se online)", "Ambiente silencioso e bem iluminado."),
    ChecklistPrompt("chk_clothes", "Separei uma roupa limpa e adequada", "Visual simples, alinhado e confortável."),
    ChecklistPrompt("chk_route", "Planejei o trajeto com 15 min de folga", "Tempo de ônibus/metrô calculado antes."),
  )
}
