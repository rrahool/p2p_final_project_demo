package com.premier.p2p.admin.member_list;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.premier.p2p.R;
import com.premier.p2p.db_config.ProfileConfig;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import customfonts.MyEditText;
import customfonts.MyTextView;
import es.dmoral.toasty.Toasty;

public class Passport_Info extends AppCompatActivity {



    private Button btnPassportchoose;
    private MyTextView btnNext;

    private ImageView imgPassport,imgBack;

    private MyEditText txtPassportNo;





    private String DATA_URL ="http://android.cseiiuc.cf/p2p/show_passport_info.php?cell=";

    private String KEY_PHOTO = "photo";
    private String KEY_NAME = "name";
    private String KEY_CELL = "cell";



    private ProgressDialog loading;
    MyTextView btnNext2,btnBack;

    String userCell;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_passport__info);

        btnNext=(MyTextView)findViewById(R.id.btnNext);

        txtPassportNo=(MyEditText)findViewById(R.id.txtPassportNo);

        btnPassportchoose=(Button) findViewById(R.id.btnPassport);
        imgPassport=(ImageView)findViewById(R.id.imgPassport);

        userCell = getIntent().getExtras().getString("cell");



        getSupportActionBar().setHomeButtonEnabled(true); //for back button
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);//for back button
        getSupportActionBar().setTitle("Passport Info");

        getData();

        btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(Passport_Info.this,Bank_Full_Details.class);
                intent.putExtra("cell",userCell);
                startActivity(intent);
            }
        });

    }


    private void getData() {

        //showing progress dialog
        loading = new ProgressDialog(Passport_Info.this);
        loading.setIcon(R.drawable.wait_icon);
        loading.setTitle("Loading");
        loading.setMessage("Please wait....");
        loading.show();


        String url = DATA_URL + userCell;  // url for connecting php file

        StringRequest stringRequest = new StringRequest(url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                loading.dismiss();
                showJSON(response);
            }
        },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {

                        Log.d("Volley Error","Error:"+error);
                        //  Toast.makeText(getActivity(), "No Internet Connection!", Toast.LENGTH_LONG).show();
                        Toasty.error(Passport_Info.this, "No Internet Connection!", Toast.LENGTH_LONG).show();
                        loading.dismiss();
                    }
                });

        RequestQueue requestQueue = Volley.newRequestQueue(Passport_Info.this);
        requestQueue.add(stringRequest);
    }


    private void showJSON(String response) {


        String name = "";
        String photo = "";



        try {
            JSONObject jsonObject = new JSONObject(response);
            JSONArray result = jsonObject.getJSONArray(ProfileConfig.JSON_ARRAY);
            JSONObject ProfileData = result.getJSONObject(0);

            name = ProfileData.getString(KEY_NAME);
            photo = ProfileData.getString(KEY_PHOTO);


        } catch (JSONException e) {
            e.printStackTrace();
        }

        Log.d("response",name);

        Log.d("img url",photo);
        Glide.with(this)
                .load(photo)  // img url
                .placeholder(R.drawable.load_image)
                .error(R.drawable.not_found)
                .into(imgPassport);

        txtPassportNo.setText("Passport No: "+name);
        txtPassportNo.setEnabled(false);



    }



    //for back button
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                // app icon in action bar clicked; goto parent activity.
                this.finish();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

}
