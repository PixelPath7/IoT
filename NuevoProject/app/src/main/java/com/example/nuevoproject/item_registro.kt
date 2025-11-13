package com.example.nuevoproject

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley

class item_registro : AppCompatActivity() {

    private lateinit var etIpArduino: EditText
    private lateinit var tvLuz: TextView
    private lateinit var tvPuerta: TextView
    private lateinit var btnAbrir: Button
    private lateinit var btnCerrar: Button
    private lateinit var btnApagarLuz: Button
    private lateinit var request_view: WebView
    private lateinit var btnSync: Button

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.item_registro)

        etIpArduino = findViewById(R.id.etIpArduino)
        tvLuz = findViewById(R.id.tvLuz)
        tvPuerta = findViewById(R.id.tvPuerta)
        btnAbrir = findViewById(R.id.btnAbrir)
        btnCerrar = findViewById(R.id.btnCerrar)
        btnApagarLuz = findViewById(R.id.btnApagarLuz)
        btnSync = findViewById(R.id.vincular)
        request_view = findViewById(R.id.request_view)

        btnAbrir.visibility = View.GONE
        btnCerrar.visibility = View.GONE
        btnApagarLuz.visibility = View.GONE


        request_view.settings.javaScriptEnabled = true

        btnSync.setOnClickListener {
            comando_webview("", true)
        }

        btnAbrir.setOnClickListener {
            comando_webview("/H")
        }
        btnCerrar.setOnClickListener {
            comando_webview("/L")
        }
        btnApagarLuz.setOnClickListener {

            comando_webview("/L")
            comando_webview("/L")
        } // Se envia dos veces para apagar la luz
    }


    private fun comando_webview(ruta: String, sync: Boolean = false) {

        val ip = etIpArduino.text.toString().trim()
        if (ip.isEmpty()) {
            Toast.makeText(this, "Ingresa la IP del Arduino", Toast.LENGTH_SHORT).show()
            return
        }

        val url = "http://$ip$ruta"

        request_view.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)

                // Ejecutar JS para obtener el HTML
                request_view.evaluateJavascript(
                    "(function() { return document.documentElement.outerHTML; })();"
                ) { html ->
                    // html es un String con el contenido HTML

                    // Si es que se esta sincronizando primero verifica que funciona la pagina
                    if (sync) {
                        verificar_html(html)
                    } else {
                        actualizarEstado(html)
                    }
                }
            }
        }

        request_view.loadUrl(url)
    }

    private fun verificar_html(html: String) {



        if ("Garage" in html)  {
            btnSync.visibility = View.GONE
            etIpArduino.visibility = View.GONE

            btnAbrir.visibility = View.VISIBLE
            btnCerrar.visibility = View.VISIBLE
            btnApagarLuz.visibility = View.VISIBLE

            actualizarEstado(html)
        } else {
            Toast.makeText(this, "No se logro sincronizar, intenta de nuevo.", Toast.LENGTH_LONG).show()
        }
    }

    private fun actualizarEstado(html: String) {
        if ("Puerta cerrada" in html) {
            tvPuerta.text = "Puerta: Cerrada"
        } else {
            tvPuerta.text = "Puerta: Abierta"
        }

        if ("Luz Encendida" in html) {
            tvLuz.text = "Luz: Apagada"
        } else {
            tvLuz.text = "Luz: Encendida"
        }
    }
}
