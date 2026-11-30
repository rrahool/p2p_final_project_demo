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

public class Registration_Step2 extends AppCompatActivity implements View.OnClickListener {


    private static final int PERMISSION_REQUEST_CODE = 1;




    private Button btnPassportchoose;
    private MyTextView btnUpload;

    private ImageView imgPassport,imgBack;

    private MyEditText txtPassportNo;

    private Bitmap bitmap;

    private int PICK_IMAGE_REQUEST = 1;

    private String UPLOAD_URL ="http://android.cseiiuc.cf/p2p/passport_upload.php";

    private String KEY_IMAGE = "image";
    private String KEY_NAME = "name";
    private String KEY_CELL = "cell";


    MyTextView btnNext2,btnBack;

    String userCell;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration__step2);

     //   btnNext2=(MyTextView)findViewById(R.id.btnNext2);
        btnUpload=(MyTextView)findViewById(R.id.btnUpload);

        txtPassportNo=(MyEditText)findViewById(R.id.txtPassportNo);

        btnPassportchoose=(Button) findViewById(R.id.btnPassport);
        imgPassport=(ImageView)findViewById(R.id.imgPassport);
        imgBack=(ImageView)findViewById(R.id.signinback);

        btnBack=(MyTextView)findViewById(R.id.btnBack);

        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent=new Intent(Registration_Step2.this,Registration_Step1.class);
                startActivity(intent);

            }
        });

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(Registration_Step2.this,Main_Nav.class);

            }
        });


        SharedPreferences sharedPreferences;

        //Fetching cell from shared preferences
        sharedPreferences =getSharedPreferences(LoginConfig.SHARED_PREF_NAME, Context.MODE_PRIVATE);
        String cell = sharedPreferences.getString(LoginConfig.CELL_SHARED_PREF, "Not Available");
        userCell = cell;


        btnPassportchoose.setOnClickListener(this);



        btnUpload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {


                String passport_no=txtPassportNo.getText().toString();
                if(passport_no.isEmpty())
                {
                    Toast.makeText(Registration_Step2.this, "Please input passport no", Toast.LENGTH_SHORT).show();
                }

                else {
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
        if (ActivityCompat.shouldShowRequestPermissionRationale(Registration_Step2.this, android.Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
            Toast.makeText(Registration_Step2.this, " Please allow this permission in App Settings.", Toast.LENGTH_LONG).show();
        } else {
            ActivityCompat.requestPermissions(Registration_Step2.this, new String[]{android.Manifest.permission.WRITE_EXTERNAL_STORAGE}, PERMISSION_REQUEST_CODE);
        }
    }

    private boolean checkPermission() {
        int result = ContextCompat.checkSelfPermission(Registration_Step2.this, android.Manifest.permission.WRITE_EXTERNAL_STORAGE);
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
                    Toast.makeText(Registration_Step2.this, "Permission Granted Successfully! ", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(Registration_Step2.this, "Permission Denied :( ", Toast.LENGTH_LONG).show();
                }
                break;
        }
    }



    public String getStringImage(Bitmap bitmap){
        Log.i("MyHitesh",""+bitmap);
        ByteArrayOutputStream baos=new  ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG,50, baos);
        byte [] b=baos.toByteArray();
        String temp=Base64.encodeToString(b, Base64.DEFAULT);


        return temp;
    }


    public void uploadImage(){


        final ProgressDialog loading = ProgressDialog.show(this,"Uploading...","Please wait...",false,false);
        RequestQueue requestQueue = Volley.newRequestQueue(Registration_Step2.this);

        StringRequest stringRequest = new StringRequest(Request.Method.POST, UPLOAD_URL, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {

                //Disimissing the progress dialog
                loading.dismiss();
                Log.i("Myresponse",""+response);
                Toasty.success(Registration_Step2.this, ""+response, Toast.LENGTH_SHORT).show();

                Intent intent=new Intent(Registration_Step2.this,Registration_Step3.class);
                startActivity(intent);

                finish();

            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.i("Mysmart",""+error);
                loading.dismiss();
                Toast.makeText(Registration_Step2.this, ""+error, Toast.LENGTH_SHORT).show();

            }
        }){
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String,String> param = new HashMap<>();

                String name=txtPassportNo.getText().toString().trim();
                String image = getStringImage(bitmap);
                Log.i("Mynewsam",""+image);


                param.put(KEY_NAME,name);
                param.put(KEY_CELL,userCell);
                param.put(KEY_IMAGE,image);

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
                imgPassport.setImageBitmap(bitmap);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void onClick(View v) {

        if(v == btnPassportchoose){
            showFileChooser();
        }

        if(v == btnUpload){
            uploadImage();
        }
    }
}
