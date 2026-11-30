package com.premier.p2p.admin.share_info;

import android.content.Intent;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;

import com.premier.p2p.R;
import com.premier.p2p.nav_drawer.share.my_share.My_Share;

public class Share_Info extends AppCompatActivity {


    Button btnIndividualShare,btnCompanyShare;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_share__info);


        getSupportActionBar().setHomeButtonEnabled(true); //for back button
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);//for back button
        getSupportActionBar().setTitle("Share Info");

        btnIndividualShare=(Button)findViewById(R.id.btnIndividualShare);
        btnCompanyShare=(Button)findViewById(R.id.btnCompanyShare);


        btnIndividualShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(Share_Info.this, My_Share.class);
                intent.putExtra("share_type","individual");
                intent.putExtra("account_type","admin");
                startActivity(intent);

            }
        });

        btnCompanyShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent=new Intent(Share_Info.this, My_Share.class);
                intent.putExtra("share_type","company");
                intent.putExtra("account_type","admin");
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
