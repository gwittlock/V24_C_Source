
import Weng.System.*;
import Weng.Math.*;
import Weng.Modeler.*;
import java.util.Vector;

public class part_outline implements WengMacro
{
	private final boolean DEBUG = false;
	
	public part_outline()
	{
	}

	// This method is used by the Macro/Execute menu,
	// and applies REC toolpath the users selection set.		
	public void main()
	{
		try
		{
			part_outline part_outline = new part_outline();				
			part_outline.Execute();	
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}

	// This method is used when called by another class (eg. as obj.Execute())
	public void Execute()
	{
		Apply();
	}
	
	private void Apply()
	{
		Box2d		box;
		DbProfile	dbProfile;
		DbTool		dbTool;
		DbTool		prev_tool;
		
		box = Model.Box2d();
		
		prev_tool = Model.ActiveToolGet();
		
		dbTool = Model.ToolGet("Part_Outline");
		if (dbTool == null)
		{
			dbTool = new DbTool("Part_Outline");
			dbTool.Color( DbEntity.RGB(255,255,0) );
		}
		
		Model.ActiveToolSet( dbTool );
		
		dbProfile = new DbProfile();
		
		dbProfile.Append(
			new DbLine(
					box.Xmin(), box.Ymin(), 0.,
					box.Xmin(), box.Ymax(), 0. ) );
		
		dbProfile.Append(
			new DbLine(
					box.Xmin(), box.Ymax(), 0.,
					box.Xmax(), box.Ymax(), 0. ) );
		
		dbProfile.Append(
			new DbLine(
					box.Xmax(), box.Ymax(), 0.,
					box.Xmax(), box.Ymin(), 0. ) );
		
		dbProfile.Append(
			new DbLine(
					box.Xmax(), box.Ymin(), 0.,
					box.Xmin(), box.Ymin(), 0. ) );
		
		Model.ActiveToolSet( prev_tool );
	}
}
