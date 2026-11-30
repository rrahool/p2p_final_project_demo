package com.premier.p2p.nav_drawer.share;


import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;

import com.premier.p2p.R;
import com.premier.p2p.nav_drawer.share.my_share.My_Share;

/**
 * A simple {@link Fragment} subclass.
 */
public class Share extends Fragment {

    ImageView btnAdd;


    ListView CustomList;
    String userCell;
    private ProgressDialog loading;

    int MAX_SIZE=999999;
    Button btnMyShare,btnIndividualShare,btnCompanyShare;

    public String myLoanId[]=new String[MAX_SIZE];
    public String myCell[]=new String[MAX_SIZE];
    public String myAmount[]=new String[MAX_SIZE];
    public String myPercentage[]=new String[MAX_SIZE];
    public String myDuration[]=new String[MAX_SIZE];
    public String borrowerName[]=new String[MAX_SIZE];


    public Share() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(final LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View v= inflater.inflate(R.layout.fragment_share, container, false);
        btnAdd=(ImageView)v.findViewById(R.id.btnAdd);
        btnMyShare=(Button)v.findViewById(R.id.btnMyShare);
        btnIndividualShare=(Button)v.findViewById(R.id.btnIndividualSahre);
        btnCompanyShare=(Button)v.findViewById(R.id.btnCompanyShare);



        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent=new Intent(getActivity(),AddShare.class);

                intent.putExtra("share_type","individual");
                startActivity(intent);

            }
        });


        btnMyShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(getActivity(), My_Share.class);
                intent.putExtra("share_type","personal");
                intent.putExtra("account_type","not_admin");
                startActivity(intent);
            }
        });

        btnIndividualShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(getActivity(), My_Share.class);
                intent.putExtra("share_type","individual");
                intent.putExtra("account_type","not_admin");
                startActivity(intent);

            }
        });

        btnCompanyShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent=new Intent(getActivity(), My_Share.class);
                intent.putExtra("share_type","company");
                intent.putExtra("account_type","not_admin");
                startActivity(intent);


            }
        });


        return v;
    }


    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        //you can set the title for your toolbar here for different fragments different titles
        getActivity().setTitle("Share");


    }
}
