package com.example.laba2;


import android.content.Context;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Button;
import android.widget.Toast;

import com.example.laba2.db.DBHelper;

public class AddTaskFragment extends Fragment {
    private EditText etTitle, etDesc;
    private DBHelper db;
    private static final String KEY_TITLE = "k_title";
    private static final String KEY_DESC = "k_desc";

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        db = new DBHelper(context);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_add_task, container, false);
        etTitle = v.findViewById(R.id.et_title);
        etDesc = v.findViewById(R.id.et_desc);
        Button btnSave = v.findViewById(R.id.btn_save);

        if (savedInstanceState != null) {
            etTitle.setText(savedInstanceState.getString(KEY_TITLE, ""));
            etDesc.setText(savedInstanceState.getString(KEY_DESC, ""));
        }

        btnSave.setOnClickListener(view -> {
            String title = etTitle.getText().toString().trim();
            String desc = etDesc.getText().toString().trim();
            if (TextUtils.isEmpty(title)) {
                etTitle.setError("Введите заголовок");
                return;
            }
            try {
                long id = db.addTask(title, desc);
                if (id > 0) {
                    Toast.makeText(getContext(), "Задача добавлена", Toast.LENGTH_SHORT).show();
                    etTitle.setText("");
                    etDesc.setText("");
                    if (getActivity() instanceof MainActivity) {
                        ((MainActivity) getActivity()).showListFragment();
                    }
                } else {
                    Toast.makeText(getContext(), "Ошибка добавления", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(getContext(), "Ошибка при добавлении: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        return v;
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_TITLE, etTitle.getText().toString());
        outState.putString(KEY_DESC, etDesc.getText().toString());
    }
}
