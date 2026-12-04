package com.example.zd3_2_giniyatullina

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity


//Экран авторизации.

//Стили полей ввода и кнопки лежат в res/drawable:
//cursor.xml — цвет курсора;
//edit_bg.xml — фон и подчёркивание поля (в фокусе становится бирюзовым);
//button_bg.xml — фон кнопки

class SignInActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_in)

        val email = findViewById<EditText>(R.id.email)
        val password = findViewById<EditText>(R.id.password)
        val loginButton = findViewById<Button>(R.id.loginButton)

        loginButton.setOnClickListener {
            val emailText = email.text.toString().trim()
            val passwordText = password.text.toString()

            if (emailText.isEmpty() || passwordText.isEmpty()) {
                AlertDialog.Builder(this)
                    .setTitle(R.string.error)
                    .setMessage(R.string.fill_fields)
                    .setPositiveButton(R.string.ok, null)
                    .show()
            } else {
                startActivity(Intent(this, MoviesActivity::class.java))
                finish()
            }
        }
    }
}
