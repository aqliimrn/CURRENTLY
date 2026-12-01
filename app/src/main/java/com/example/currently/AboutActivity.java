package com.example.currently;

import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        // Connect the GitHub card
        View githubCard = findViewById(R.id.githubCard);

        // Open GitHub repository when clicked
        githubCard.setOnClickListener(v -> {

            String githubUrl = "https://github.com/aqliimrn/CURRENTly";

            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(githubUrl));
            startActivity(intent);

        });
    }
}