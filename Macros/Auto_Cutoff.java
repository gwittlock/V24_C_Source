//mac.Cutoff_Setback|dbl|Setback|0.005
//mac.X_Distance|dbl|X Distance|0.0




import Weng.System.*;
import Weng.Modeler.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.CodeGen.*;
import java.io.*;
import java.util.*;
import Weng.Access.*;;

public class Auto_Cutoff implements WengMacro
{

	// This method is called via the Regenerate button.
	public void main()
	{
////mac.Cutoff_Tool|tool|Cut Off Tool|
////mac.CutBackTool|tool|Cut Back Tool| 4000 WATT|


		dbCutOffTool = Model.ToolByStation(1);
		//CutOff_Dist= Double.parseDouble( Model.StringGet( "mac.X_Distance" ));
		CutOff_Dist=  Model.DoubleGet( "mac.X_Distance" );
		CutOff_Setback = Model.DoubleGet( "mac.Cutoff_Setback" );


		try
		{


			dbFeature = SlitExecute( dbCutOffTool, 90, CutOff_Dist, CutOff_Setback );

			//Msg.Display("THe Feature ID is < " + dbFeature.Id() + " > ");

			dbWorkzone = WorkzoneGet();

			Selector.All( true );
			Selector.Add( dbFeature );
			Editor.ReverseSelected();

			if ((dbFeature != null) && (dbWorkzone != null))
				{
					//Msg.Display( "workzone:" + dbWorkzone );
					dbWorkzone.Append( dbFeature );
				}
			else
				{
					//Msg.Display( "workzone not fond:");
					CreateZone2();
					dbWorkzone = WorkzoneGet();
					//Msg.Display( "workzone:" + dbWorkzone.Id() );

					cmd = "Feature:Modify: id=" + dbWorkzone.Id() + ",selected=1";

					Portal.Execute( cmd );


				}
				Selector.Flush();
		}


		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}

	}

	private DbFeature WorkzoneGet()
	{
		return ( Model.FeatureGet("_repo_zone_2") );
	}


	private DbFeature SlitExecute(
			DbTool dbTool, double angle, double step, double setback )
	{
		int Zone2ID;

		DbFeature	dbFeature;
		String		cmd;
		int			id;

		dbFeature = null;  // assume failure.

		Msg.Display( "Toolpath:Slit:"
			+ " toolid=" + dbTool.Id()
			+ ",ang=" + angle
			+ ",step=" + step
			+ ",setback=" + setback);

		cmd = "Toolpath:Slit:"
			+ " toolid=" + dbTool.Id()
			+ ",ang=" + angle
			+ ",step=" + step
			+ ",setback=" + setback;

		if ( Portal.Execute( cmd ) )
		{
			id = Portal.IntGet("id");
			dbFeature = new DbFeature();
			dbFeature.Id( id );
		}

		return dbFeature;
	}

	private boolean CreateZone2()
	{
		String		cmd;

		double matlength = Model.DoubleGet("Length");
		double matwidth = Model.DoubleGet("Width");
		double 	RepoAmt = 0;


		Portal.Execute("zone:update:_zone_num=2,_zone_bottom=" + matwidth
						+ ",_zone_left=" + (RepoAmt) +",_zone_right="
							+ matlength + ",_zone_top=0,hold_type=0,_hold_x="
							+ (matlength/2)+ ",_hold_y=" + matwidth/2);
		Zone2ID = Portal.IntGet("id");
		CreatedZone2 = true;
		return true;
	}

		DbTool dbCutOffTool;
		double CutOff_Dist,CutOff_Setback;
		String cmd;
		boolean 	CreatedZone2;
		DbFeature 	dbFeature;
		DbFeature 	owner;
		DbHole 		dbHole;
		DbFeature	dbWorkzone;
		int			Zone2ID;

}
