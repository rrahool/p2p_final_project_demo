package com.premier.p2p.db_config;

/**
 * Created by Noor Mohammed on 28-Jul-2017.
 */

public class Reg1Config {
    //access db from device
    public static final String STEP1_URL = "http://android.cseiiuc.cf/p2p/regstep1.php";

    //Keys for email and password as defined in our $_POST['key'] in login.php
    public static final String KEY_NAME = "name";
    public static final String KEY_FNAME = "fname";
    public static final String KEY_MNAME = "mname";
    public static final String KEY_ADDRESS = "address";
    public static final String KEY_PADDRESS = "paddress";
    public static final String KEY_CELL = "cell";



    //If server response is equal to this that means reg1 is successful
    public static final String STEP1_SUCCESS = "success";

    //If server response is equal to this that means reg1 is error
    public static final String STEP1_ERROR = "failure";





}


