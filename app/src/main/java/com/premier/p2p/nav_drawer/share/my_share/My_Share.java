package com.premier.p2p.nav_drawer.share.my_share;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.Toast;

import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.premier.p2p.R;
import com.premier.p2p.db_config.LoginConfig;
import com.premier.p2p.db_config.MyLoanConfig;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

import es.dmoral.toasty.Toasty;

public class My_Share extends AppCompatActivity {



    public static final String DATA_URL = "http://android.cseiiuc.cf/p2p/show_year.php";

    public static final String KEY_YEAR = "year";
    ListView CustomList;
    ImageView imgNoData;
    String userCell,getShareType,getAccountType;
    private ProgressDialog loading;
    int MAX_SIZE=999;
    public String myCell[]=new String[MAX_SIZE];
    public String myYear[]=new String[MAX_SIZE];
    public String myPercentage[]=new String[MAX_SIZE];
    public String myDuration[]=new String[MAX_SIZE];
    public String myLoanID[]=new String[MAX_SIZE];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_share);

        getSupportActionBar().setHomeButtonEnabled(true); //for back button
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);//for back button
        getSupportActionBar().setTitle("Share");

        imgNoData=(ImageView)findViewById(R.id.imgNoData);

        CustomList=(ListView)findViewById(R.id.my_share_list);

        SharedPreferences sharedPreferences,prefMode;

        //Fetching cell from shared preferences
        sharedPreferences =getSharedPreferences(LoginConfig.SHARED_PREF_NAME, Context.MODE_PRIVATE);
        String cell = sharedPreferences.getString(LoginConfig.CELL_SHARED_PREF, "Not Available");
        userCell = cell;

        Log.d("CELL",userCell);


        getShareType=getIntent().getExtras().getString("share_type");

        getAccountType=getIntent().getExtras().getString("account_type");

        getData();

    }


    private void getData() {

        //loading = ProgressDialog.show(this,"Please wait...","Fetching...",false,false);

        //showing progress dialog
        loading = new ProgressDialog(My_Share.this);
        loading.setIcon(R.drawable.wait_icon);
        loading.setTitle("Loading");
        loading.setMessage("Please wait....");
        loading.show();

        String url = DATA_URL+"?cell="+userCell+"&account_type="+getAccountType+"&share_type="+getShareType;

        Log.d("URL",url);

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

                        loading.dismiss();
                        Toasty.error(My_Share.this, "Network Error!", Toast.LENGTH_LONG).show();
                    }
                });

        RequestQueue requestQueue = Volley.newRequestQueue(My_Share.this);
        requestQueue.add(stringRequest);
    }



    private void showJSON(String response) {



        JSONObject jsonObject = null;
        ArrayList<HashMap<String, String>> list = new ArrayList<HashMap<String, String>>();
        try {
            jsonObject = new JSONObject(response);
            JSONArray result = jsonObject.getJSONArray(MyLoanConfig.JSON_ARRAY);



            if (result.length()==0)
            {
                Toasty.error(My_Share.this, "No Share Available!", Toast.LENGTH_SHORT).show();
                imgNoData.setImageResource(R.drawable.nodata);

            }

            else {
                for (int i = 0; i < result.length(); i++) {
                    JSONObject jo = result.getJSONObject(i);
                    String year = jo.getString(KEY_YEAR);

                    myYear[i] = jo.getString(KEY_YEAR);
//                myPercentage[i]=jo.getString(MyLoanConfig.KEY_PERCENTAGE);
//                myDuration[i]=jo.getString(MyLoanConfig.KEY_DURATION);
//                myLoanID[i]=jo.getString(MyLoanConfig.KEY_LOAN_ID);


                    HashMap<String, String> user_msg = new HashMap<>();
                    user_msg.put(KEY_YEAR, year);


                    list.add(user_msg);
                }
            }

        } catch (JSONException e) {
            e.printStackTrace();
        }

        ListAdapter adapter = new SimpleAdapter(
                My_Share.this, list, R.layout.my_share_list_items,
                new String[]{KEY_YEAR},
                new int[]{R.id.txtYear});
        CustomList.setAdapter(adapter);



        CustomList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int position, long l) {



                Intent intent=new Intent(My_Share.this,Share_Month.class);
                intent.putExtra("year",myYear[position]);
                intent.putExtra("share_type",getShareType);
                intent.putExtra("account_type",getAccountType);
                startActivity(intent);



            }
        });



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
