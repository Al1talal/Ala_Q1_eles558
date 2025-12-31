package com.example.ala_q1_eles558;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // UI Elements
    private EditText studentNameInput, course1Input, course2Input, course3Input;
    private Button calculateButton, clearButton, emailButton;
    private TextView totalText, averageText, gradeText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Connect UI elements to variables using their IDs
        studentNameInput = findViewById(R.id.editTextText1);
        course1Input = findViewById(R.id.editTextText2);
        course2Input = findViewById(R.id.editTextText3);
        course3Input = findViewById(R.id.editTextText4);

        calculateButton = findViewById(R.id.button1);
        clearButton = findViewById(R.id.button2);
        emailButton = findViewById(R.id.button3);

        totalText = findViewById(R.id.textView3);
        averageText = findViewById(R.id.textView4);
        gradeText = findViewById(R.id.textView5);

        // Set listeners for button clicks
        calculateButton.setOnClickListener(v -> calculateResults());
        clearButton.setOnClickListener(v -> clearForm());
        emailButton.setOnClickListener(v -> sendEmail());
    }

    private void calculateResults() {
        // Validate that all fields are filled
        String name = studentNameInput.getText().toString().trim();
        String mark1Str = course1Input.getText().toString().trim();
        String mark2Str = course2Input.getText().toString().trim();
        String mark3Str = course3Input.getText().toString().trim();

        if (name.isEmpty() || mark1Str.isEmpty() || mark2Str.isEmpty() || mark3Str.isEmpty()) {
            Toast.makeText(this, R.string.error_empty_field, Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // Convert marks to numbers
            double mark1 = Double.parseDouble(mark1Str);
            double mark2 = Double.parseDouble(mark2Str);
            double mark3 = Double.parseDouble(mark3Str);

            // Validate that marks are within the 0-100 range
            if (mark1 < 0 || mark1 > 100 || mark2 < 0 || mark2 > 100 || mark3 < 0 || mark3 > 100) {
                Toast.makeText(this, R.string.error_invalid_mark, Toast.LENGTH_SHORT).show();
                return;
            }

            // Perform calculations
            double total = mark1 + mark2 + mark3;
            double average = total / 3.0;
            String grade = getGradeFromAverage(average);

            // Update the UI with the results
            totalText.setText(getString(R.string.total_label) + " " + String.format(Locale.US, "%.0f", total));
            averageText.setText(getString(R.string.average_label) + " " + String.format(Locale.US, "%.2f", average));
            gradeText.setText(getString(R.string.grade_label) + " " + grade);

        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.error_invalid_mark, Toast.LENGTH_SHORT).show();
        }
    }

    private String getGradeFromAverage(double average) {
        if (average >= 90) {
            return "A";
        } else if (average >= 80) {
            return "B";
        } else if (average >= 70) {
            return "C";
        } else if (average >= 60) {
            return "D";
        } else {
            return "F";
        }
    }

    private void clearForm() {
        // Clear all input fields
        studentNameInput.setText("");
        course1Input.setText("");
        course2Input.setText("");
        course3Input.setText("");

        // Reset the result text views to their default state
        totalText.setText(R.string.total_label);
        averageText.setText(R.string.average_label);
        gradeText.setText(R.string.grade_label);

        // Set focus back to the first input field for better user experience
        studentNameInput.requestFocus();
    }

    private void sendEmail() {
        // Get the current results from the TextViews
        String name = studentNameInput.getText().toString().trim();
        String total = totalText.getText().toString();
        String average = averageText.getText().toString();
        String grade = gradeText.getText().toString();

        // Check if results have been calculated before sending
        if (name.isEmpty() || total.equals(getString(R.string.total_label))) {
            Toast.makeText(this, R.string.error_no_results, Toast.LENGTH_SHORT).show();
            return;
        }

        // Prepare the email content
        String subject = String.format(getString(R.string.email_subject_template), name);
        String body = "Hello,\n\nHere are the results for " + name + ":\n\n" +
                total + "\n" +
                average + "\n" +
                grade + "\n\nThank you.";

        // Create and launch the email intent
        Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
        emailIntent.setData(Uri.parse("mailto:")); // Ensures only email apps respond
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, subject);
        emailIntent.putExtra(Intent.EXTRA_TEXT, body);

        try {
            startActivity(Intent.createChooser(emailIntent, getString(R.string.email_chooser_title)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.error_no_email_clients, Toast.LENGTH_SHORT).show();
        }
    }
}
