package com.example.zd2_v2

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar

class SignInScreen : AppCompatActivity() {
    private lateinit var emailEt: EditText
    private lateinit var passwordEt: EditText
    private lateinit var rootView: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_in_screen)

        emailEt = findViewById(R.id.Email)
        passwordEt = findViewById(R.id.Password)
        // Получаем корневой view для Snackbar
        rootView = findViewById(android.R.id.content)
    }

    fun enter(view: View) {
        clickButton()
    }

    private fun clickButton() {
        val eml = emailEt.text.toString().trim()
        val pas = passwordEt.text.toString().trim()
        if (Validate(eml, pas)) {
            val intent = Intent(this@SignInScreen, MainScreen::class.java)
            startActivity(intent)
        }
    }

    private fun Validate(email: String, password: String): Boolean {
        var isValid = true

        // Валидация email
        if (email.isEmpty()) {
            showSnackbar("Введите E-mail")
            isValid = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showSnackbar("Введите корректный E-mail")
            isValid = false
        }

        // Валидация пароля
        if (password.isEmpty()) {
            showSnackbar("Введите пароль")
            isValid = false
        } else if (password.length < 8) {
            showSnackbar("Пароль должен содержать минимум 8 символов")
            isValid = false
        }

        return isValid
    }

    private fun showSnackbar(message: String) {
        Snackbar.make(rootView, message, Snackbar.LENGTH_LONG)
            .setAction("OK") {  }
            .show()
    }
}