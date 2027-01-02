/*
var [ fodder | nop | Slitting Parameters | 0 ]
var [ angle  | dbl | Slitting Angle | 90. ]
var [ step  | dbl | Step Over | 12. ]
var [ setback | dbl | Set Back Distance | 0.032 ]
BEGIN_MACRO
*/

import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;

//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
// General Thermodynamics
//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
// Extends the Create/Slit function by providing set-back distance.
// 2007.06.07 (PE) -- Initial version
public class Slit implements WengMacro
{
	static final boolean DEBUG = false;
	
	public void main()
	{
		DbFeature	dbFeature;
		DbFeature	dbWorkzone;
		DbTool	dbTool;
		String	cmd;
		double	angle;
		double	step;
		double	setback;
		int		id;
		
		try
		{
			Msg.DiagnosticsEnable( DEBUG );
		
			angle = VarSys.DblGet("angle",0.);
			step = VarSys.DblGet("step",0.);
			setback  = VarSys.DblGet("setback",0.);
			
			// If we can not select a tool as parameter from
			// the user-defined vars then we must hard-code the
			// selection here based upon some station number,
			dbTool = Model.ToolByStation( 108 );
			
			Msg.Diagnostic( "tool:" + dbTool + "  angle:" + angle +
				"  step:" + step + "  setback:" + setback );
			
			if (dbTool != null)
			{
				dbFeature = SlitExecute( dbTool, angle, step, setback );
				Msg.Diagnostic( "slitting feature:" + dbFeature );
	
				dbWorkzone = WorkzoneGet();
				Msg.Diagnostic( "workzone:" + dbWorkzone );
				
				if ((dbFeature != null) && (dbWorkzone != null))
					dbWorkzone.Append( dbFeature );
					
				Viewer.FullView();
			}
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	
		Msg.DiagnosticsEnable( false );
	}
	
	private DbFeature SlitExecute(
		DbTool	dbTool, double angle, double step, double setback )
	{
		DbFeature	dbFeature;
		String		cmd;
		int			id;
		
		dbFeature = null;  // assume failure.
		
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
	
	private DbFeature WorkzoneGet()
	{
		return ( Model.FeatureGet("_repo_zone_1") );
	}
}
