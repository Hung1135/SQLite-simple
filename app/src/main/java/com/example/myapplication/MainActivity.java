package com.example.myapplication;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper db;

    private Button btnCreateDatabase, btnDeleteDatabase;
    private Button btnCreateTable, btnDeleteTable;
    private Button btnInsertLop, btnDeleteLop, btnUpdateLop, btnQueryLop;
    private Button btnInsertStudent, btnQueryStudent;

    private EditText edtTableName;
    private EditText edtInsertMaLop, edtInsertTenLop;
    private EditText edtDeleteMaLop;
    private EditText edtUpdateMaLop, edtUpdateTenLop;
    private EditText edtTenSinhVien, edtMaLopSinhVien;
    private EditText edtQueryMaLop;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);
        bindViews();
        setListeners();
    }

    private void bindViews() {
        btnCreateDatabase = findViewById(R.id.btnCreateDatabase);
        btnDeleteDatabase = findViewById(R.id.btnDeleteDatabase);
        btnCreateTable    = findViewById(R.id.btnCreateTable);
        btnDeleteTable    = findViewById(R.id.btnDeleteTable);
        btnInsertLop      = findViewById(R.id.btnInsertLop);
        btnDeleteLop      = findViewById(R.id.btnDeleteLop);
        btnUpdateLop      = findViewById(R.id.btnUpdateLop);
        btnQueryLop       = findViewById(R.id.btnQueryLop);
        btnInsertStudent  = findViewById(R.id.btnInsertStudent);
        btnQueryStudent   = findViewById(R.id.btnQueryStudent);

        edtTableName     = findViewById(R.id.edtTableName);
        edtInsertMaLop   = findViewById(R.id.edtInsertMaLop);
        edtInsertTenLop  = findViewById(R.id.edtInsertTenLop);
        edtDeleteMaLop   = findViewById(R.id.edtDeleteMaLop);
        edtUpdateMaLop   = findViewById(R.id.edtUpdateMaLop);
        edtUpdateTenLop  = findViewById(R.id.edtUpdateTenLop);
        edtTenSinhVien   = findViewById(R.id.edtTenSinhVien);
        edtMaLopSinhVien = findViewById(R.id.edtMaLopSinhVien);
        edtQueryMaLop    = findViewById(R.id.edtQueryMaLop);
    }

    private void setListeners() {

        btnCreateDatabase.setOnClickListener(v -> {
            db.createDatabase();
            toast("Đã tạo database");
        });

        btnDeleteDatabase.setOnClickListener(v ->
                confirm("Xóa toàn bộ database?", "Thao tác này không thể hoàn tác.", () -> {
                    db.deleteDatabase();
                    db = new DatabaseHelper(this);
                    toast("Đã xóa database");
                })
        );


        btnCreateTable.setOnClickListener(v -> {
            db.createTable();
            toast("Đã tạo bảng tbllop & tblsinhvien");
        });

        btnDeleteTable.setOnClickListener(v -> {
            String name = get(edtTableName);
            if (name.isEmpty()) { toast("Nhập tên bảng cần xóa"); return; }
            confirm("Xóa bảng \"" + name + "\"?", "Dữ liệu sẽ mất vĩnh viễn.", () -> {
                db.deleteTable(name);
                toast("Đã xóa bảng: " + name);
                edtTableName.setText("");
            });
        });

        btnInsertLop.setOnClickListener(v -> {
            String malop  = get(edtInsertMaLop);
            String tenlop = get(edtInsertTenLop);
            if (malop.isEmpty() || tenlop.isEmpty()) {
                toast("Nhập đầy đủ mã lớp và tên lớp");
                return;
            }
            try {
                db.insertLop(malop, tenlop);
                toast("Đã thêm lớp: " + tenlop);
                edtInsertMaLop.setText("");
                edtInsertTenLop.setText("");
            } catch (Exception e) {
                toast("Lỗi: " + e.getMessage());
            }
        });
        btnDeleteLop.setOnClickListener(v -> {
            String malop = get(edtDeleteMaLop);
            if (malop.isEmpty()) { toast("Nhập mã lớp cần xóa"); return; }
            confirm("Xóa lớp \"" + malop + "\"?", null, () -> {
                db.deleteLop(malop);
                toast("Đã xóa lớp: " + malop);
                edtDeleteMaLop.setText("");
            });
        });

        btnUpdateLop.setOnClickListener(v -> {
            String malop  = get(edtUpdateMaLop);
            String tenlop = get(edtUpdateTenLop);
            if (malop.isEmpty() || tenlop.isEmpty()) {
                toast("Nhập đầy đủ mã lớp và tên lớp mới");
                return;
            }
            db.updateLop(malop, tenlop);
            toast("Đã cập nhật lớp: " + malop);
            edtUpdateMaLop.setText("");
            edtUpdateTenLop.setText("");
        });

        btnQueryLop.setOnClickListener(v ->
                showResult("Danh sách lớp", db.getAllLop())
        );

        btnInsertStudent.setOnClickListener(v -> {
            String tensv = get(edtTenSinhVien);
            String malop = get(edtMaLopSinhVien);
            if (tensv.isEmpty() || malop.isEmpty()) {
                toast("Nhập đầy đủ tên sinh viên và mã lớp");
                return;
            }
            db.insertSinhVien(tensv, malop);
            toast("Đã thêm sinh viên: " + tensv);
            edtTenSinhVien.setText("");
            edtMaLopSinhVien.setText("");
        });

        btnQueryStudent.setOnClickListener(v -> {
            String malop = get(edtQueryMaLop);
            if (malop.isEmpty()) { toast("Nhập mã lớp cần tra cứu"); return; }
            showResult("Sinh viên lớp " + malop, db.getSinhVienByMaLop(malop));
            edtQueryMaLop.setText("");
        });
    }

    private String get(EditText edt) {
        CharSequence s = edt.getText();
        return s != null ? s.toString().trim() : "";
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    private void showResult(String title, String body) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(TextUtils.isEmpty(body) ? "(Không có dữ liệu)" : body)
                .setPositiveButton("Đóng", null)
                .show();
    }

    private void confirm(String title, String msg, Runnable onConfirm) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(msg)
                .setPositiveButton("Xác nhận", (d, w) -> onConfirm.run())
                .setNegativeButton("Hủy", null)
                .show();
    }
}