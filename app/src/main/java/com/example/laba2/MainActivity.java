package com.example.laba2;

import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

public class MainActivity extends AppCompatActivity {

    private static final String FRAG_LIST = "list";
    private static final String FRAG_ADD = "add";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnAdd = findViewById(R.id.btn_add);
        Button btnList = findViewById(R.id.btn_list);

        btnAdd.setOnClickListener(v -> showAddFragment());
        btnList.setOnClickListener(v -> showListFragment());

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.container, new TaskListFragment(), FRAG_LIST)
                    .commit();
        }
    }

    private void replaceFragment(Fragment frag, String tag) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.container, frag, tag)
                .addToBackStack(null)
                .commit();
    }

    public void showAddFragment() {
        replaceFragment(new AddTaskFragment(), FRAG_ADD);
    }

    public void showListFragment() {
        replaceFragment(new TaskListFragment(), FRAG_LIST);
    }

    @Override
    public void onBackPressed() {
        FragmentManager fm = getSupportFragmentManager();
        if (fm.getBackStackEntryCount() > 0) {
            fm.popBackStack();
        } else {
            super.onBackPressed();
        }
    }
}
