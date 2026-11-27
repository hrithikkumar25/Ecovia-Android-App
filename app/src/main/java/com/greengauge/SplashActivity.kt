package com.greengauge

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.OvershootInterpolator
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import com.greengauge.databinding.ActivitySplashBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private var leafAnimator: ValueAnimator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Initial view states
        binding.flLogoContainer.alpha = 0f
        binding.flLogoContainer.scaleX = 0.6f
        binding.flLogoContainer.scaleY = 0.6f

        binding.splashAppName.alpha = 0f
        binding.splashAppName.translationY = 30f

        binding.splashTagline.alpha = 0f
        binding.splashTagline.translationY = 20f

        binding.splashProgress.alpha = 0f

        // 2. Orchestrated entrance animations
        val logoScaleX = ObjectAnimator.ofFloat(binding.flLogoContainer, "scaleX", 0.6f, 1f)
        val logoScaleY = ObjectAnimator.ofFloat(binding.flLogoContainer, "scaleY", 0.6f, 1f)
        val logoAlpha = ObjectAnimator.ofFloat(binding.flLogoContainer, "alpha", 0f, 1f)

        val logoSet = AnimatorSet().apply {
            playTogether(logoScaleX, logoScaleY, logoAlpha)
            duration = 750
            interpolator = OvershootInterpolator(1.2f)
        }

        val nameAlpha = ObjectAnimator.ofFloat(binding.splashAppName, "alpha", 0f, 1f)
        val nameTransY = ObjectAnimator.ofFloat(binding.splashAppName, "translationY", 30f, 0f)
        val nameSet = AnimatorSet().apply {
            playTogether(nameAlpha, nameTransY)
            duration = 500
            interpolator = AccelerateDecelerateInterpolator()
        }

        val taglineAlpha = ObjectAnimator.ofFloat(binding.splashTagline, "alpha", 0f, 1f)
        val taglineTransY = ObjectAnimator.ofFloat(binding.splashTagline, "translationY", 20f, 0f)
        val taglineSet = AnimatorSet().apply {
            playTogether(taglineAlpha, taglineTransY)
            duration = 450
            interpolator = AccelerateDecelerateInterpolator()
        }

        val progressAlpha = ObjectAnimator.ofFloat(binding.splashProgress, "alpha", 0f, 1f).apply {
            duration = 350
        }

        AnimatorSet().apply {
            play(logoSet).before(nameSet)
            play(nameSet).before(taglineSet)
            play(taglineSet).before(progressAlpha)
            start()
        }

        // 3. Subtle floating rotation for the leaf icon
        leafAnimator = ValueAnimator.ofFloat(-6f, 6f).apply {
            duration = 1200
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener { anim ->
                val rotation = anim.animatedValue as Float
                binding.splashLogo.rotation = rotation
            }
            start()
        }

        // 4. Smooth transition to destination
        lifecycleScope.launch {
            delay(1700)
            val currentUser = FirebaseAuth.getInstance().currentUser
            val destination = if (currentUser != null) {
                MainActivity::class.java
            } else {
                AuthActivity::class.java
            }
            startActivity(Intent(this@SplashActivity, destination))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        leafAnimator?.cancel()
        leafAnimator = null
    }
}
