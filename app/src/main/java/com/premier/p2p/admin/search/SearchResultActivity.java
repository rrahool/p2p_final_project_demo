package com.premier.p2p.admin.search;

import android.app.ProgressDialog;
import android.content.Intent;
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
import com.premier.p2p.admin.member_list.Member_Details;
import com.premier.p2p.db_config.MyLoanConfig;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

import es.dmoral.toasty.Toasty;

public class SearchResultActivity extends AppCompatActivity {

    ListView CustomList;
    String getSearchType,getSearchTxt;
    private ProgressDialog loading;

    ImageView imgNoData;

    public static final String DATA_URL = "http://android.cseiiuc.cf/p2p/search_result.php?";

    public static final String KEY_NAME="name";
    public static final String KEY_EMAIL="email";
    public static final String KEY_CELL="cell";

    int MAX_SIZE=999999;
    public String myCell[]=new String[MAX_SIZE];
    public String myName[]=new String[MAX_SIZE];
    public String myEmail[]=new String[MAX_SIZE];


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_result);


        CustomList=(ListView)findViewById(R.id.searchMemberListView);
        imgNoData=(ImageView)findViewById(R.id.imgNoData);

        getSupportActionBar().setHomeButtonEnabled(true); //for back button
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);//for back button
        getSupportActionBar().setTitle("Search Result");

        getData();
    }
    private void getData() {

        //loading = ProgressDialog.show(this,"Please wait...","Fetching...",false,false);

        //showing progress dialog
        loading = new ProgressDialog(SearchResultActivity.this);
        loading.setIcon(R.drawable.wait_icon);
        loading.setTitle("Searching");
        loading.setMessage("Please wait....");
        loading.show();


        getSearchType=getIntent().getExtras().getString("searchType").trim();
        getSearchTxt=getIntent().getExtras().getString("searchTxt").trim();

        Log.d("Values",""+getSearchTxt+ " "+getSearchTxt);

        String url = DATA_URL+getSearchType+"="+getSearchTxt ;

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
                        Toasty.error(SearchResultActivity.this, "Network Error!", Toast.LENGTH_LONG).show();
                    }
                });

        RequestQueue requestQueue = Volley.newRequestQueue(SearchResultActivity.this);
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
                Toasty.error(this, "No Members Available!", Toast.LENGTH_SHORT).show();
                imgNoData.setImageResource(R.drawable.nodata);
                Intent intent=new Intent(SearchResultActivity.this,Search_Activity.class);
                startActivity(intent);
            }

            Toasty.success(this, result.length()+" member found!", Toast.LENGTH_SHORT).show();

            for (int i = 0; i < result.length(); i++) {
                JSONObject jo = result.getJSONObject(i);
                String name = jo.getString(KEY_NAME);
                String email = jo.getString(KEY_EMAIL);
                String cell = jo.getString(KEY_CELL);

                //String myCell[]=new String[result.length()];
                //String myCell[]=new String[result.length()];
                myName[i]=jo.getString(KEY_NAME);
                myEmail[i]=jo.getString(KEY_EMAIL);
                myCell[i]=jo.getString(KEY_CELL);






                HashMap<String, String> user_msg = new HashMap<>();
                user_msg.put(KEY_NAME, name);
                user_msg.put(KEY_EMAIL,email);
                user_msg.put(KEY_CELL,cell);

                list.add(user_msg);
            }

        } catch (JSONException e) {
            e.printStackTrace();
        }

        ListAdapter adapter = new SimpleAdapter(
                SearchResultActivity.this, list, R.layout.member_search_items,
                new String[]{KEY_NAME, KEY_EMAIL,KEY_CELL},
                new int[]{R.id.txtMemberName, R.id.txtAmount,R.id.txtSearchCell});
        CustomList.setAdapter(adapter);




        CustomList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int position, long l) {



                Intent intent=new Intent(SearchResultActivity.this,Member_Details.class);
                intent.putExtra("cell",myCell[position]);

                Log.d("CELL",myCell[position]);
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
