package com.janeullah.hellokotlin

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.janeullah.hellokotlin.databinding.ActivityWelcomeBinding

class WelcomeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityWelcomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.preservePaddingAroundSystemBars()
        binding.welcomeText.text = getString(R.string.greeting, intent.getStringExtra("user").orEmpty())
    }
}
