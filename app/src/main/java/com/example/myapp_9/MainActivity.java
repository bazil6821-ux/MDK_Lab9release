package com.example.myapp_9;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        
        // Принудительно устанавливаем шрифт программно
        applyFontToBottomNavigation(bottomNav);

        // По умолчанию скрываем меню, если мы на экране онбординга
        bottomNav.setVisibility(View.GONE);

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_dashboard) {
                replaceFragment(new DashboardFragment());
                return true;
            } else if (itemId == R.id.nav_training) {
                replaceFragment(new TrainingFragment());
                return true;
            } else if (itemId == R.id.nav_diet) {
                // replaceFragment(new DietFragment()); // Если будет создан
                return true;
            } else if (itemId == R.id.nav_profile) {
                // replaceFragment(new ProfileFragment()); // Если будет создан
                return true;
            }
            return false;
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new OnboardingFragment())
                    .commit();
        }
    }

    public void showBottomNavigation(boolean show) {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        if (bottomNav != null) {
            bottomNav.setVisibility(show ? View.VISIBLE : View.GONE);
        }
    }

    public void navigateToDashboard() {
        showBottomNavigation(true);
        replaceFragment(new DashboardFragment());
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        bottomNav.setSelectedItemId(R.id.nav_dashboard);
    }

    public void navigateToTraining() {
        showBottomNavigation(true);
        replaceFragment(new TrainingFragment());
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        bottomNav.setSelectedItemId(R.id.nav_training);
    }

    public void replaceFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    private void applyFontToBottomNavigation(BottomNavigationView navigationView) {
        Typeface typeface = ResourcesCompat.getFont(this, R.font.droidsans);
        // Используем post, чтобы дождаться, пока иерархия будет полностью построена
        navigationView.post(() -> {
            ViewGroup menuView = (ViewGroup) navigationView.getChildAt(0);
            for (int i = 0; i < menuView.getChildCount(); i++) {
                View itemView = menuView.getChildAt(i);
                // В Material3 метки находятся внутри контейнера, который может иметь разные ID
                // Мы будем искать TextView рекурсивно
                findAndApplyFont(itemView, typeface);
            }
        });
    }

    private void findAndApplyFont(View view, Typeface typeface) {
        if (view instanceof TextView) {
            ((TextView) view).setTypeface(typeface);
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                findAndApplyFont(group.getChildAt(i), typeface);
            }
        }
    }
}
