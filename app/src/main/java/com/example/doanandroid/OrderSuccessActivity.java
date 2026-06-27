package com.example.doanandroid;

import android.content.Intent;
import android.os.Bundle;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;

public class OrderSuccessActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_success);

        ImageView ivCheck = findViewById(R.id.iv_success_check);
        TextView tvMessage = findViewById(R.id.tv_success_message);
        TextView tvSubMessage = findViewById(R.id.tv_success_sub_message);
        MaterialButton btnContinue = findViewById(R.id.btn_continue_shopping);

        // Hide elements initially
        tvMessage.setAlpha(0f);
        tvMessage.setTranslationY(50f);
        
        tvSubMessage.setAlpha(0f);
        tvSubMessage.setTranslationY(50f);
        
        btnContinue.setAlpha(0f);
        btnContinue.setTranslationY(50f);

        // Bounce animation for checkmark
        ivCheck.setScaleX(0f);
        ivCheck.setScaleY(0f);
        ivCheck.animate()
               .scaleX(1f)
               .scaleY(1f)
               .setDuration(800)
               .setInterpolator(new OvershootInterpolator())
               .withEndAction(() -> {
                   // Slide up and fade in for texts and button
                   tvMessage.animate()
                            .alpha(1f)
                            .translationY(0f)
                            .setDuration(400)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();
                   
                   tvSubMessage.animate()
                            .alpha(1f)
                            .translationY(0f)
                            .setStartDelay(100)
                            .setDuration(400)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();
                   
                   btnContinue.animate()
                            .alpha(1f)
                            .translationY(0f)
                            .setStartDelay(200)
                            .setDuration(400)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();
               })
               .start();

        btnContinue.setOnClickListener(v -> {
            Intent intent = new Intent(this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }
}
