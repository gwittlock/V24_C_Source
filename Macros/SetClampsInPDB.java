
import Weng.System.*;
import Weng.Modeler.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.CodeGen.*;
import java.io.*;
import java.util.*;
import Weng.Access.*;;

public class SetClampsInPDB implements WengMacro
{
		private final boolean DEBUG = false;

		// This method is called via the Regenerate button.
		public void main()
		{
			//Msg.Debug( true );

			try
			{
				key = Registry.REGROOT + "\\Fabrication\\FileOpen";
				DBPATH = Registry.StringGet( key, "LastPDB" );

				if (DEBUG) Msg.Display("The Key is < " + key + " >" + " The PDB Name is < " + DBPATH + " >");
				SetClampLocations(s_ClampLocText);

			}


			catch (Exception e)
			{
				ExceptionPrinter.StackTracePrint( e );
			}
		}

		private void SetClampLocations( String ClampTest )
		{
			AccessDb	db;
			AccessQuery	query;
			String		sql;

			db = AccessDb.Create();
			if ( db.Open(DBPATH) )
			{
				query = AccessQuery.Create( db );

			//	sql = "SELECT * FROM [Setup] "
			//		+ "WHERE (DialogDisplay=" +DOUBLE_QUOTE +  s_clampFieldName + DOUBLE_QUOTE +")";
				sql = "UPDATE [Tool Crib] set [Life].[Value] = '" + NewValue + "' Where ([Tool Crib].[ID] =" + ToolID + " )";

				sql =

				query.ExecuteUpdate( sql );

				//query.MoveIncr(0);

				//query.StrSet( "VBValue", s_ClampLocText);
				//query.IntGet("Life");

				if (DEBUG) Msg.Display(" The BValue is < " + sReturn + " > ");


				AccessQuery.Destroy( query );
			}

			db.Close();
			AccessDb.Destroy( db );
		}

		String key;
		String DBPATH;
		String DOUBLE_QUOTE = "\"";
		String sReturn;

		String s_ClampLocText = "This is a test";
		String s_clampFieldName = "Result Path";

		boolean	b_FoundIt = false;
	}
