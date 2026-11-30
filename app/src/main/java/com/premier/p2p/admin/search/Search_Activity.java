package com.premier.p2p.admin.search;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.premier.p2p.R;

import customfonts.MyTextView;
import es.dmoral.toasty.Toasty;

public class Search_Activity extends AppCompatActivity {


    Button btnSearchType,btnCategory;
    EditText txtLocation,txtSearchText;
    MyTextView btnSearch;

    String type;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);


        getSupportActionBar().setHomeButtonEnabled(true); //for back button
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);//for back button
        getSupportActionBar().setTitle("Search Member");

        txtLocation=(EditText)findViewById(R.id.txtLocation);
        txtSearchText=(EditText)findViewById(R.id.txtSearchText);


        btnSearch=(MyTextView)findViewById(R.id.btnSearch);


        btnSearchType =(Button) findViewById(R.id.btnSearchType);

        btnSearchType.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                final String[] searchList={"Cell","Email"};

                AlertDialog.Builder builder = new AlertDialog.Builder( Search_Activity.this);
                builder.setTitle("Search By");
                builder.setIcon(R.drawable.search);


                builder.setCancelable(false);
                builder.setItems(searchList, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int position) {
                        switch (position) {


                            case 0:

                                txtLocation.setText(searchList[0]);
                                type="phn_number";
                                break;

                            case 1:

                                txtLocation.setText(searchList[1]);
                                type="email";
                                break;

                        }
                    }
                });
                builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {

                    @Override
                    public void onClick(DialogInterface dialog, int position) {
                        dialog.dismiss();
                    }
                });


                AlertDialog searchTypeDialog = builder.create();

                searchTypeDialog.show();


            }
        });



        btnSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String searcType=txtLocation.getText().toString().trim();
                String searchTxt=txtSearchText.getText().toString().trim();

                if(searcType.isEmpty())
                {
                    Toasty.info(Search_Activity.this, "Please Select Search Type!", Toast.LENGTH_SHORT).show();
                }

                else if(searchTxt.isEmpty())
                {
                    Toasty.info(Search_Activity.this, "Please enter text!", Toast.LENGTH_SHORT).show();
                }


                else {
                    Intent intent = new Intent(Search_Activity.this, SearchResultActivity.class);
                    intent.putExtra("searchType", type);
                    intent.putExtra("searchTxt", searchTxt);
                    startActivity(intent);
                }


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

