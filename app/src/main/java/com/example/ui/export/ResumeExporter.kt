package com.example.ui.export

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.print.PrintAttributes
import android.print.PrintManager
import android.text.TextUtils
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.data.model.Resume

object ResumeExporter {

  private var activePrintWebView: WebView? = null

  fun openExternalUrl(context: Context, url: String): Boolean {
    return try {
      val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
      context.startActivity(intent)
      true
    } catch (_: Exception) {
      false
    }
  }

  fun shareResumeAsText(context: Context, resume: Resume) {
    val body = buildString {
      appendLine(resume.fullName.ifBlank { "Seu Nome Completo" }.uppercase())
      val loc = listOf(resume.neighborhood, resume.cityState).filter { it.isNotBlank() }.joinToString(", ")
      if (loc.isNotBlank()) appendLine(loc)
      val contacts = listOf(resume.phone, resume.email, resume.linkedinUrl).filter { it.isNotBlank() }
      if (contacts.isNotEmpty()) appendLine(contacts.joinToString(" | "))
      appendLine()
      if (resume.targetRole.isNotBlank() || resume.objective.isNotBlank()) {
        appendLine("OBJETIVO PROFISSIONAL")
        if (resume.targetRole.isNotBlank()) appendLine("Área desejada: ${resume.targetRole}")
        if (resume.objective.isNotBlank()) appendLine(resume.objective)
        appendLine()
      }
      if (resume.educationLevel.isNotBlank() || resume.institution.isNotBlank()) {
        appendLine("FORMAÇÃO ACADÊMICA")
        appendLine(
          listOf(resume.educationLevel, resume.institution, resume.graduationYear)
            .filter { it.isNotBlank() }
            .joinToString(" — ")
        )
        appendLine()
      }
      if (resume.projectsText.isNotBlank()) {
        appendLine("PROJETOS E ATIVIDADES")
        appendLine(resume.projectsText)
        appendLine()
      }
      if (resume.coursesText.isNotBlank()) {
        appendLine("CURSOS COMPLEMENTARES")
        appendLine(resume.coursesText)
        appendLine()
      }
      if (resume.skills.isNotEmpty()) {
        appendLine("HABILIDADES E COMPETÊNCIAS")
        appendLine(resume.skills.joinToString(" • "))
        appendLine()
      }
      if (resume.languagesText.isNotBlank()) {
        appendLine("IDIOMAS")
        appendLine(resume.languagesText)
      }
    }

    val sendIntent =
      Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Currículo - ${resume.fullName.ifBlank { "Primeiro Emprego" }}")
        putExtra(Intent.EXTRA_TEXT, body)
      }
    context.startActivity(Intent.createChooser(sendIntent, "Compartilhar currículo"))
  }

  fun printOrSavePdf(context: Context, resume: Resume, onStarted: () -> Unit, onError: (String) -> Unit) {
    try {
      val webView = WebView(context)
      activePrintWebView = webView

      webView.webViewClient =
        object : WebViewClient() {
          override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean =
            false

          override fun onPageFinished(view: WebView?, url: String?) {
            try {
              val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
              if (printManager == null) {
                onError("Serviço de impressão/PDF indisponível neste dispositivo.")
                activePrintWebView = null
                return
              }
              val safeFileName =
                resume.fullName
                  .ifBlank { "Primeiro_Passo" }
                  .replace(Regex("[^a-zA-Z0-9_-]"), "_")
              val jobName = "Curriculo_$safeFileName"
              val printAdapter = webView.createPrintDocumentAdapter(jobName)
              val attributes =
                PrintAttributes.Builder()
                  .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                  .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                  .build()
              printManager.print(jobName, printAdapter, attributes)
              onStarted()
            } catch (e: Exception) {
              onError(e.localizedMessage ?: "Falha ao abrir gerador de PDF.")
            } finally {
              activePrintWebView = null
            }
          }
        }

      val html = buildBrazilianResumeHtml(resume)
      webView.loadDataWithBaseURL(null, html, "text/html; charset=utf-8", "UTF-8", null)
    } catch (e: Exception) {
      activePrintWebView = null
      onError(e.localizedMessage ?: "Não foi possível preparar o PDF.")
    }
  }

  private fun esc(value: String): String = TextUtils.htmlEncode(value).replace("\n", "<br/>")

  private fun buildBrazilianResumeHtml(resume: Resume): String {
    val name = esc(resume.fullName.ifBlank { "Seu Nome Completo" })
    val location =
      esc(listOf(resume.neighborhood, resume.cityState).filter { it.isNotBlank() }.joinToString(", "))
    val contact =
      esc(listOf(resume.phone, resume.email, resume.linkedinUrl).filter { it.isNotBlank() }.joinToString("  •  "))
    val targetRole = esc(resume.targetRole)
    val objective = esc(resume.objective)
    val education =
      esc(
        listOf(resume.educationLevel, resume.institution, resume.graduationYear)
          .filter { it.isNotBlank() }
          .joinToString(" — ")
      )
    val projects = esc(resume.projectsText)
    val courses = esc(resume.coursesText)
    val languages = esc(resume.languagesText)
    val skillsHtml =
      if (resume.skills.isNotEmpty()) {
        resume.skills.joinToString("") { "<span class=\"chip\">${esc(it)}</span>" }
      } else {
        ""
      }

    return """
      <!DOCTYPE html>
      <html lang="pt-BR">
      <head>
        <meta charset="utf-8" />
        <style>
          @page { size: A4; margin: 18mm 18mm 18mm 18mm; }
          body {
            font-family: 'Helvetica Neue', Arial, sans-serif;
            color: #1A202C;
            line-height: 1.48;
            font-size: 11pt;
            margin: 0;
            padding: 20px;
          }
          .header {
            border-bottom: 2.5px solid #0B6E4F;
            padding-bottom: 12px;
            margin-bottom: 16px;
          }
          h1 {
            font-size: 20pt;
            margin: 0 0 4px 0;
            color: #0B6E4F;
            letter-spacing: -0.3px;
          }
          .meta {
            font-size: 10pt;
            color: #4A5568;
            margin: 2px 0;
          }
          .section {
            margin-bottom: 14px;
          }
          .section-title {
            font-size: 10.5pt;
            font-weight: 700;
            text-transform: uppercase;
            letter-spacing: 0.8px;
            color: #1D3557;
            border-bottom: 1px solid #CBD5E0;
            padding-bottom: 3px;
            margin-bottom: 6px;
          }
          .role-badge {
            font-weight: 600;
            color: #0B6E4F;
            margin-bottom: 4px;
          }
          .chip {
            display: inline-block;
            background: #EDF7F3;
            color: #0B6E4F;
            border: 1px solid #B7E4D3;
            border-radius: 999px;
            padding: 3px 10px;
            font-size: 9.5pt;
            margin: 2px 6px 4px 0;
          }
        </style>
      </head>
      <body>
        <div class="header">
          <h1>$name</h1>
          ${if (location.isNotBlank()) "<div class=\"meta\">$location</div>" else ""}
          ${if (contact.isNotBlank()) "<div class=\"meta\">$contact</div>" else ""}
        </div>

        ${if (targetRole.isNotBlank() || objective.isNotBlank()) """
        <div class="section">
          <div class="section-title">Objetivo Profissional</div>
          ${if (targetRole.isNotBlank()) "<div class=\"role-badge\">$targetRole</div>" else ""}
          ${if (objective.isNotBlank()) "<div>$objective</div>" else ""}
        </div>
        """ else ""}

        ${if (education.isNotBlank()) """
        <div class="section">
          <div class="section-title">Formação Acadêmica</div>
          <div>$education</div>
        </div>
        """ else ""}

        ${if (projects.isNotBlank()) """
        <div class="section">
          <div class="section-title">Projetos Escolares, Voluntariado e Atividades</div>
          <div>$projects</div>
        </div>
        """ else ""}

        ${if (courses.isNotBlank()) """
        <div class="section">
          <div class="section-title">Cursos Complementares e Certificados</div>
          <div>$courses</div>
        </div>
        """ else ""}

        ${if (skillsHtml.isNotEmpty()) """
        <div class="section">
          <div class="section-title">Habilidades e Competências</div>
          <div>$skillsHtml</div>
        </div>
        """ else ""}

        ${if (languages.isNotBlank()) """
        <div class="section">
          <div class="section-title">Idiomas</div>
          <div>$languages</div>
        </div>
        """ else ""}
      </body>
      </html>
    """.trimIndent()
  }
}
