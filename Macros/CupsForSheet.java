

import Weng.System.*;
import Weng.Modeler.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.CodeGen.*;
import Weng.Access.*;
import java.io.*;
import java.util.*;
import java.util.Vector;
import java.sql.*;
import java.sql.SQLException;
import java.sql.Statement;

public class CupsForSheet implements WengMacro
{
	private final boolean DEBUG = false;
	private final boolean TYPE = false;
//st.executeQuery("CREATE TABLE company " + "(co_code varchar(5), co_name VARCHAR(25) )");// May use to create table and fields

	public void main()
	{
		try
		{
			if (DEBUG) Msg.Display("Initializing");

			Initialize();
			OpenDB( MDB_Filename );
									
			double dx = Model.DoubleGet("Length");
			double dy = Model.DoubleGet("Width");
			int count;
			int vNo;
			String sql =  "Select SheetCups.* From SheetCups Where (SheetCups.Xloc < " + dx + " ) And (SheetCups.Yloc <" + dy + " )";			
					
			query.Execute( sql ); //get rid of this if you use the void
			int querycount = query.Count(); //get rid of this if you use the void

			int qindx;

			int group1cups = 0;
			int group2cups = 0;
			int group3cups = 0;
			int group4cups = 0;
			int group5cups = 0;																																									
			for (qindx = 0; qindx < querycount; ++qindx)
			{
				query.MoveIncr( ((qindx == 0) ? 0 : 1) );
				vNo = query.IntGet("ValenceNo");

				if(query.IntGet("GroupNo") == 1)	group1cups = group1cups + vNo;
				if(query.IntGet("GroupNo") == 2)	group2cups = group2cups + vNo;
				if(query.IntGet("GroupNo") == 3)	group3cups = group3cups + vNo;
				if(query.IntGet("GroupNo") == 4)	group4cups = group4cups + vNo;
				if(query.IntGet("GroupNo") == 5)	group5cups = group5cups + vNo;
			}
	    	
			String mycups = String.format("%04d",group1cups) + "," + String.format("%04d",group2cups) + "," + String.format("%04d",group3cups) + "," + String.format("%04d",group4cups) + "," + String.format("%04d",group5cups);
			Msg.Display("what are my cups " + mycups);
	    	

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


	private void QueryDestroy()
	{
		AccessQuery.Destroy( query );
	}
	
	
	private int ExecuteQuery( String mySql )
	{

		if (DEBUG) Msg.Display("The sql statement is " + mySql);

		query.Execute(mySql);

		int record_count;

		return query.Count();

	}

	private void OpenDB( String MDB_Filename)
	{
		tdbpath= MDB_Filename;	
		dbIsOpen=db.Open(tdbpath);
		query = AccessQuery.Create( db );
	}

	private void CloseDB()
	{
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
		MDB_Filename = ("C:\\Program Files (x86)\\WE-CIM\\23.0\\Database\\CMDB.mdb");

	}

	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Declarations
	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=


	AccessDb	db = AccessDb.Create();
	AccessQuery	query = null;
	String tdbpath = null;
	String MDB_Filename = null;
	File tdbFile = null;
	boolean dbIsOpen=false;
}