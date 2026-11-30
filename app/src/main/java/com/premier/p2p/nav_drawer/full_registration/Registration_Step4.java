package com.premier.p2p.nav_drawer.full_registration;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.ContextCompat;
import android.support.v7.app.AppCompatActivity;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.premier.p2p.R;
import com.premier.p2p.db_config.LoginConfig;
import com.premier.p2p.nav_drawer.Main_Nav;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import customfonts.MyEditText;
import customfonts.MyTextView;
import es.dmoral.toasty.Toasty;

public class Registration_Step4 extends AppCompatActivity implements View.OnClickListener {



    private static final int PERMISSION_REQUEST_CODE = 1;


    private Button btnBankDocchoose;
    private MyTextView btnUpload,btnBack;

    private ImageView imgBankDoc,imgBack;

    private MyEditText txtBankDocName;

    private Bitmap bitmap;

    private int PICK_IMAGE_REQUEST = 1;

    private String UPLOAD_URL ="http://android.cseiiuc.cf/p2p/bankdoc_upload.php";

    private String KEY_IMAGE = "image";
    private String KEY_NAME = "name";
    private String KEY_CELL = "cell";
    private String KEY_MODE = "mode";

    MyTextView btnNext3;

    String userCell;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration__step4);


        btnNext3=(MyTextView)findViewById(R.id.btnBankNext);
        btnUpload=(MyTextView)findViewById(R.id.btnUpload);

        txtBankDocName=(MyEditText)findViewById(R.id.txtDocName);

        btnBankDocchoose=(Button) findViewById(R.id.btnBankDoc);
        imgBankDoc=(ImageView)findViewById(R.id.imgBankDoc);

        imgBack=(ImageView)findViewById(R.id.signinback);

        btnBack=(MyTextView)findViewById(R.id.btnBack);

        btnBankDocchoose.setOnClickListener(this);


        SharedPreferences sharedPreferences;

        //Fetching cell from shared preferences
        sharedPreferences =getSharedPreferences(LoginConfig.SHARED_PREF_NAME, Context.MODE_PRIVATE);
        String cell = sharedPreferences.getString(LoginConfig.CELL_SHARED_PREF, "Not Available");
        userCell = cell;


        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent=new Intent(Registration_Step4.this,Registration_Step3.class);
                startActivity(intent);

            }
        });

        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent=new Intent(Registration_Step4.this,Registration_Step3.class);
                startActivity(intent);

            }
        });



        btnUpload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String bankdoc=txtBankDocName.getText().toString();
                if (bankdoc.isEmpty())
                {
                    Toasty.error(Registration_Step4.this, "Please input bank document name", Toast.LENGTH_SHORT).show();
                }

                else
                {

                    uploadImage();
                }

            }
        });
        // btnNext2.setOnClickListener(this);



        if (Build.VERSION.SDK_INT >= 23) {
            if (checkPermission()) {
                // Code for above or equal 23 API Oriented Device
                // Your Permission granted already .Do next code
            } else {
                requestPermission();
            }
        }

    }


    private void requestPermission() {
        if (ActivityCompat.shouldShowRequestPermissionRationale(Registration_Step4.this, android.Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
            Toast.makeText(Registration_Step4.this, " Please allow this permission in App Settings.", Toast.LENGTH_LONG).show();
        } else {
            ActivityCompat.requestPermissions(Registration_Step4.this, new String[]{android.Manifest.permission.WRITE_EXTERNAL_STORAGE}, PERMISSION_REQUEST_CODE);
        }
    }

    private boolean checkPermission() {
        int result = ContextCompat.checkSelfPermission(Registration_Step4.this, android.Manifest.permission.WRITE_EXTERNAL_STORAGE);
        if (result == PackageManager.PERMISSION_GRANTED) {
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String permissions[], int[] grantResults) {
        switch (requestCode) {
            case PERMISSION_REQUEST_CODE:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    Toast.makeText(Registration_Step4.this, "Permission Granted Successfully! ", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(Registration_Step4.this, "Permission Denied :( ", Toast.LENGTH_LONG).show();
                }
                break;
        }
    }



    public String getStringImage(Bitmap bitmap){
        Log.i("MyHitesh",""+bitmap);
        ByteArrayOutputStream baos=new  ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG,50, baos);
        byte [] b=baos.toByteArray();
        String temp= Base64.encodeToString(b, Base64.DEFAULT);


        return temp;
    }


    public void uploadImage(){


        final ProgressDialog loading = ProgressDialog.show(this,"Uploading...","Please wait...",false,false);
        RequestQueue requestQueue = Volley.newRequestQueue(Registration_Step4.this);

        StringRequest stringRequest = new StringRequest(Request.Method.POST, UPLOAD_URL, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {

                //Disimissing the progress dialog
                loading.dismiss();
                Log.i("Myresponse",""+response);


                Toast.makeText(Registration_Step4.this, ""+response, Toast.LENGTH_SHORT).show();
                Toasty.warning(Registration_Step4.this, "Please Wait For Admin Approval!", Toast.LENGTH_LONG).show();

                Intent intent=new Intent(Registration_Step4.this, Main_Nav.class);
                startActivity(intent);

                finish();
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.i("Mysmart",""+error);
                loading.dismiss();
                Toast.makeText(Registration_Step4.this, ""+error, Toast.LENGTH_SHORT).show();

            }
        }){
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String,String> param = new HashMap<>();

                String name=txtBankDocName.getText().toString().trim();
                String image = getStringImage(bitmap);
                Log.i("Mynewsam",""+image);


                param.put(KEY_NAME,name);
                param.put(KEY_CELL,userCell);
                param.put(KEY_IMAGE,image);
                param.put(KEY_MODE,"3");  //3=pending mode

                return param;
            }
        };


        //Adding request to the queue
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(DefaultRetryPolicy.DEFAULT_TIMEOUT_MS * 4, DefaultRetryPolicy.DEFAULT_MAX_RETRIES*4, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        requestQueue.add(stringRequest);


    }


    private void showFileChooser() {
        // Intent intent = new Intent();
        //  intent.setType("image/*");
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select Picture"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri filePath = data.getData();
            try {
                //Getting the Bitmap from Gallery
                bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), filePath);
                Toast.makeText(this, ""+bitmap, Toast.LENGTH_SHORT).show();
                //Setting the Bitmap to ImageView
                imgBankDoc.setImageBitmap(bitmap);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void onClick(View v) {

        if(v == btnBankDocchoose){
            showFileChooser();
        }

        if(v == btnUpload){
            uploadImage();
        }
    }
}
