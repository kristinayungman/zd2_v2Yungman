package com.example.zd2_v2

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import java.lang.Exception

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        Handler(Looper.getMainLooper()).postDelayed({
            try{
            val intent = Intent(this, SignInScreen::class.java)
            startActivity(intent)
            finish()}
            catch (e:Exception){
                e.printStackTrace()
            }
        }, 3000L)
    }
}