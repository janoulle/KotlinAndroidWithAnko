package com.janeullah.hellokotlin

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.janeullah.hellokotlin.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.preservePaddingAroundSystemBars()
        binding.helloButton.setOnClickListener {
            startActivity(Intent(this, WelcomeActivity::class.java)
                .putExtra("user", binding.editText.text.toString()))
        }
    }
}
