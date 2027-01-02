

import Weng.System.*;
import Weng.Modeler.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.CodeGen.*;
import Weng.Access.*;
import java.io.*;
import java.util.*;
import java.sql.*;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

public class Access_Voids_GK implements WengMacro
{
	private final boolean DEBUG = false;
	private final boolean TYPE = false;
	String DOUBLE_QUOTE = "\"";
//st.executeQuery("CREATE TABLE company " + "(co_code varchar(5), co_name VARCHAR(25) )");// May use to create table and fields

	public void main()
	{
		try
		{
			if (DEBUG) Msg.Display("Initializing");

			Initialize();
		//	OpenDB( MDB_Filename );
		String MDB_Filename = ("C:\\1wittlockeng\\Customers\\Greg King\\BS\\Newer_BS\\TruMatic6000.mdb");
		ConnectDB(MDB_Filename);
		double dx = Model.DoubleGet("Length");
		double dy = Model.DoubleGet("Width") ;


			//[Material].[ID] = 2
//		    String DOUBLE_QUOTE = "\"";
//			String sEXPath = DOUBLE_QUOTE + "C:\\Gary\\DB_Update_Stuff\\UpdateTable.exe" + DOUBLE_QUOTE;
//			String sMDBPath = DOUBLE_QUOTE + "V:\\Program Files (x86)\\WE-CIM\\23.0\\Database\\TruMatic6000.mdb" + DOUBLE_QUOTE;
//		    String sTableName = "Material";
//		    String sFieldName = "Cups";
//		    String sFieldValue = DOUBLE_QUOTE + "2222" + DOUBLE_QUOTE;
//		    String sWhereName = "Material_Id";
//		    String sWhereValue =  "Material_Cups";
//	    	UpdateTableVal(sEXPath,sMDBPath,sTableName,sFieldName,sFieldValue,sWhereName,sWhereValue);
			dx = Model.DoubleGet("Length");
			dy = Model.DoubleGet("Width");
			// while
			//select from "SheetCups" "Xloc" < dx & "Yloc" < dy
			// if "GroupNo" = 1 group1 = current "VanenceNo" + "VanenceNo"
	    	// if "GroupNo" = 2 group2 = current "VanenceNo" + "VanenceNo"
	    	int mysize = 10;
			//String sql =  "SELECT * FROM [ToolType] WHERE ([ToolType]=" + mysize + ")";

			String sql = "SELECT * FROM [SheetCups] WHERE ([GroupNo]=1 AND [Yloc]<" + dy +  " AND [Xloc]<" + dx + ")"

			ResultSet rs2= null;


			rs2 = ReturnRS(sql);

			in nRows = getRows(rs2);
			Portal.Execute("*admin:ewm:echo="  + DOUBLE_QUOTE+ "Table contains " + rs2.getRows() + " rows" + DOUBLE_QUOTE);
			rs2.getRow();

			rs2.last();

			rs2.beforeFirst();

//
//			// Get the column type and count
//			// using getColumnCount() method

			int column_count = getCols(rs2);

			Portal.Execute("*admin:ewm:echo=" + DOUBLE_QUOTE+ "column_count ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^" + column_count + DOUBLE_QUOTE ) ;

//			getRows(rs2);


			SetRsResults(rs2);


					String ptt = "";

						query.Execute( sql ); //get rid of this if you use the void
						int querycount = query.Count(); //get rid of this if you use the void

						Msg.Display("Count " + querycount);
						int qindx;
						for (qindx = 0; qindx < querycount; ++qindx)
						{
							query.MoveIncr( ((qindx == 0) ? 0 : 1) );
							ptt = query.IntGet("30") + "," + query.StrGet("GroupNo") + ",";
							Msg.Display("THe PTT is < " + ptt + " > ");

						}


//			String mycups = String.format("%04d",group1) + "," + String.format("%04d",group2) + "," + String.format("%04d",group3) + "," + String.format("%04d",group4) + "," + String.format("%04d",group5);
//			Msg.Display("what are my cups " + ptt);

//			UpdateTableVal("Material","Cups","5555","Material_Id" ,"10026" );

			CloseDB();
		}
		catch(Exception e)
		{
			ExceptionPrinter.StackTracePrint(e);
		}
}


	private void Initialize()
	{

		ClassVarsInit();
		if (DEBUG) Msg.Display("VarsInit");

		SymbolsInit();
		if (DEBUG) Msg.Display("SymbolsInit");

		if (DEBUG) Msg.Display("Finished initializing");

	}

	private void UpdateTableVal(String sEXPath, String sMDBPath, String sTableName, String sFieldName, String sFieldValue, String sWhereName, String sWhereValue  )
	{


        try
        {
        		String[] CMD_ARRAY = { sEXPath, sMDBPath, sTableName, sFieldName, sFieldValue, sWhereName, sWhereValue };

        		for (String s : CMD_ARRAY);
//				Msg.Display(s);

				Process p = Runtime.getRuntime().exec(CMD_ARRAY);

				p.waitFor();

        }
    	catch (Exception ex)
    	{
       	 System.out.println("Oops! an error has occurred.");
        }


	}

	private void QueryDestroy()
	{
		AccessQuery.Destroy( query );
	}


	public static Connection getConnection (String db_url){
	    Connection conn = null;
	    try{
	        Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
	        conn = DriverManager.getConnection(db_url);
	    }catch(Exception e){
	        e.printStackTrace();
	    }
	    return conn;
	}


public static void ConnectDB(String Gary){

        try {

            Class.forName("sun.jdbc.odbc.JdbcOdbcDriver");

            String accessFileName = "C:\\1wittlockeng\\Customers\\Greg King\\BS\\Newer_BS\\cmdb.mdb";

            String connURL="jdbc:odbc:DRIVER={Microsoft Access Driver (*.mdb, *.accdb)};DBQ="+accessFileName;

            Connection con = DriverManager.getConnection(connURL, "","");

            Msg.Display("A1");

            Statement stmt = con.createStatement();

            //stmt.execute("select * from student"); // execute query in table student

            //ResultSet rs = stmt.getResultSet(); // get any Result that came from our query

            //if (rs != null)
             //while ( rs.next() ){

             //   System.out.println("Name: " + rs.getString("Name") + " ID: "+rs.getString("ID"));
             //   }

             //   stmt.close();
              //  con.close();
            }
            catch (Exception err) {
                System.out.println("ERROR: " + err);
            }
    }




	private ResultSet ReturnRS(String query)
	 {
		ResultSet rs = null;
		Msg.Display("The SQL IS < " + query + " >");
	  try
		  {
			Msg.Display("Foobar");
	 	 //Creating the Statement

			try
			{

            Class.forName("sun.jdbc.odbc.JdbcOdbcDriver");
            Msg.Display("B1");

            String accessFileName = "C:\\1wittlockeng\\Customers\\Greg King\\BS\\Newer_BS\\cmdb.mdb";
            Msg.Display("B2");

            String connURL="jdbc:odbc:DRIVER={Microsoft Access Driver (*.mdb, *.accdb)};DBQ="+accessFileName;
            Msg.Display("B3");

            Connection con = DriverManager.getConnection(connURL, "","");
            Msg.Display("B4");

            Statement stmt = con.createStatement();
            Msg.Display("B5");

			Msg.Display("6 and the query is < " + query  + " >");

	      	//Executing the query
	      	rs = stmt.executeQuery(query);

	      	Msg.Display("The number of rows in ResultSet is < " + getRows(rs) + " >");

	      	//conn.close();


	      	Msg.Display("7");

			}
            catch(	ClassNotFoundException e)

            {

            	Msg.Display("Class Not Found");
			}
			//SetRsResults(rs);

	      //Moving the cursor from default position to 1st row.
	     // rs.next();
	      //Current record details.

		 }
 	catch (SQLException e)
       	{
			Msg.Display("Hello");
   			e.printStackTrace();

  		}

  		return rs;
 }

 public int getCols(ResultSet rs)
 {
 	int totalCols = 0;
	try
	{
		rs.beforeFirst();
		rs.last();
	//	ResultSetMetaData rsMetaData = rs.getMetaData();
	//	ResultSetMetaData rsMetaData = rs.getMetaData();
		ResultSetMetaData resultSetMetaData = rs.getMetaData();

	}
	catch(Exception ex)
	{

        return 0;

	}
	return 0;
 	resultSetMetaData.getColumnCount();
 }

 public int getRows(ResultSet rs){
    int totalRows = 0;

	try {

		Msg.Display("Getting the row count");
//            Class.forName("sun.jdbc.odbc.JdbcOdbcDriver");
//
//            String accessFileName = "C:\\1wittlockeng\\Customers\\Greg King\\BS\\Newer_BS\\cmdb.mdb";
//
//            String connURL="jdbc:odbc:DRIVER={Microsoft Access Driver (*.mdb, *.accdb)};DBQ="+accessFileName;
//
//            Connection con = DriverManager.getConnection(connURL, "","");
//
//            Statement stmt = con.createStatement();



        rs.last();
        totalRows = rs.getRow();

    	Msg.Display("The record count is < " + totalRows + " >");

        rs.beforeFirst();

        //conn.close();
    }
    catch(Exception ex)  {
        return 0;
    }

    return totalRows ;
}

 public void SetRsResults(ResultSet rs)
    {
    	int ni = 0;

		Msg.Display("WE are getting the values");

    	try
    	{

			String query = "Select SheetCups.* From SheetCups Where (SheetCups.Xloc < " + dx + " ) And (SheetCups.Yloc <" + dy + "1 )";
			try
			{
				Class.forName("sun.jdbc.odbc.JdbcOdbcDriver");
	            Msg.Display("B1");

			}
			catch(Exception ex)
			{
        			//ex.printStackTrace();
		    }

            String accessFileName = "C:\\1wittlockeng\\Customers\\Greg King\\BS\\Newer_BS\\cmdb.mdb";
            Msg.Display("B2");

            String connURL="jdbc:odbc:DRIVER={Microsoft Access Driver (*.mdb, *.accdb)};DBQ="+accessFileName;
            Msg.Display("B3");

            Connection con = DriverManager.getConnection(connURL, "","");
            Msg.Display("B4");

            Statement stmt = con.createStatement();
            Msg.Display("B5");

			Msg.Display("6 and the query is < " + query  + " >");


	      	//Executing the query
	      	rs = stmt.executeQuery(query);

    		Msg.Display("A2and number of rows is < " + getRows(rs) + " >");
    		rs.last();
    		rs.first();


		    	while (rs.next())
		    		{
		    			Msg.Display("The ni is < " + ni + " >" );
				        // Creating an ArrayList of Object type
				        ArrayList<Object> arr = new ArrayList<Object>();

				        // Inserting String value in arr FUCK ME REALLY REALLY FUCK ME did you see what I was doing?NO
				        arr.add(rs.getString("ID"));

				        //  Inserting Integer value in arr
				        arr.add(rs.getString("CupNo"));

				        //  Inserting Long value in arr
				        arr.add(rs.getString("Yloc"));

				        // Inserting Double value in arr
				        arr.add(rs.getString("ValenceNo"));
				        Msg.Display(" The ValenceNo is < " + rs.getString("ValenceNo") + " >");

				        //  Inserting Float value in arr
				        arr.add(rs.getString("GroupNo"));

				        arr.add(rs.getString("Xloc"));



				        	ni = ni + 1;
		    		}
    	}



    	catch (SQLException e)
       	{

   			//e.printStackTrace();

  		}


    }

public static void display(ArrayList<Object> arr)
    {
        for (int i = 0; i < arr.size(); i++) {
            Msg.Display(arr.get(i) + " ");
        }
    }

// public static List<Map<String, String, String, String, String, String>> getRecordsFromResultSet(ResultSet rs) throws SQLException
// 	{
        // list the column names in the result
//       String[] columnNames = new String[rs.getMetaData().getColumnCount()];
//        for (int i = 0; i < columnNames.length; i++)
//            columnNames[i] = rs.getMetaData().getColumnName(i + 1);
//        // create a Map from each row
//        List<Map<String, String, String, String, String, String>> records = new Vector<Map<String, String, String, String, String, String>>();
//        while (rs.next()) {
//            Map<String, String, String, String, String, String> record = new HashMap<String, String, String, String, String, String>(columnNames.length);
//            for (int i = 0; i < columnNames.length; i++) {
//                String columnName = columnNames[i];
//                String columnValue = rs.getString(columnName);
//                String columnName1 = columnNames[i];
//                String columnValue1 = rs.getString(columnName);
//                String columnName2 = columnNames[i];
//                String columnValue2 = rs.getString(columnName);
//                String columnName3 = columnNames[i];
//                String columnValue3 = rs.getString(columnName);
//                String columnName4 = columnNames[i];
//                String columnValue4 = rs.getString(columnName);
//                String columnName5 = columnNames[i];
//                String columnValue5 = rs.getString(columnName);
//
//
//               // record.put(columnName, columnValue);
//            }
//            records.add(record);
        //}
        //return records;
 //   }

	private int ExecuteQuery( String mySql )
	{

		if (DEBUG) Msg.Display("The sql statement is " + mySql);

		query.Execute(mySql);

		int record_count;

		return query.Count();

	}

	private void OpenDB( String MDB_Filename)
	{
//				Msg.Display("we are here");
		tdbpath= MDB_Filename;
//		Msg.Display("tdbpath = " + tdbpath);

		dbIsOpen=db.Open(tdbpath);
//		Msg.Display("dbIsOpen = " + dbIsOpen);

		query = AccessQuery.Create( db );
//		Msg.Display("query = " + query);

	}

	private void CloseDB()
	{
		//conn.close();
		db.Close();
		AccessDb.Destroy( db );
		dbIsOpen=false;

	}
	private void ClassVarsInit()
	{
//		MDB_Filename = ("V:\\Program Files (x86)\\WE-CIM\\23.0\\Database\\TruMatic6000.mdb");
//		OpenDB( MDB_Filename);
	}

	private void SymbolsInit()
	{
		//MDB_Filename = ("C:\\Program Files (x86)\\WE-CIM\\23.0\\Database\\CMDB.mdb");

	}

	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Declarations
	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=




	Vector<Integer> toolInfo = new Vector<Integer>();
	Vector<String> WZGinfo = new Vector<String>();
	Vector<String> Material = new Vector<String>();
	Vector<String> partName = new Vector<String>();// part name
	Vector<Integer> q = null;
	double dx;
	double dy;

	Connection connection = null;
	AccessDb	db = AccessDb.Create();
	AccessQuery	query = null;
	String tdbpath = null;
	//String MDB_Filename = null;
	File tdbFile = null;
	boolean dbIsOpen=false;
}