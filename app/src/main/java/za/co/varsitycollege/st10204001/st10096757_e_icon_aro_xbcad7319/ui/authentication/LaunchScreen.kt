package za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.ui.authentication

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319.R

class LaunchScreen : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_launch_screen)

        // Delay to simulate loading
        Handler(Looper.getMainLooper()).postDelayed({
            // After the splash screen, start the SignInActivity
            val intent = Intent(this@LaunchScreen, SignIn::class.java)
            startActivity(intent)
            finish() // To close the SplashActivity
        }, 3000) // Delay for 3 seconds

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}