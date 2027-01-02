//mac.mytool|Tool|Select Tool:|0
//mac.cmdtext|str|Command Text:|<enter value>
//mac.fontsize|int|Font Size|30
//mac.AnchorPoint|nop|Anchor Point|0
//mac.dx|dbl|Handle X:|0
//mac.dy|dbl|Handle Y:|0


import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;
import Weng.Math.*;

public class HideHoles implements WengMacro
{
	private boolean DEBUG = true;

	// This method is called via the Regenerate button.
	public void main()
	{
		String MyText =  Model.StringGet( "mac.cmdtext" );
		int nTextID ,textsize;

		textsize=Model.IntGet( "mac.fontsize" );

		double mylength = Model.DoubleGet( "length" );
		double mywidth = Model.DoubleGet( "width" );
		DbArc	dbArc;
		DbLine	dbLine;
		DbEntity dbEntity = null;
		double dx = Model.DoubleGet("mac.dx");
		double dy = Model.DoubleGet("mac.dy");

		int		count, indx, type ;

		try
		{
			Msg.Display("Length: < " + dx + " >  WIdth " + dy + ">");
			Point anchor = new Point(dx, dy, 0. );

			new DbCommand( anchor, "M00 " +
				MyText );

			nTextID = Portal.IntGet("id");
			Portal.Execute("*selector:select:id=" + nTextID);
			Portal.Execute("Attrib:Selected:Set: name=label_size,value=" + textsize + ",type=3");
			Viewer.RefreshView();



			count = Selector.Count();

			if (DEBUG) Msg.Diagnostic( "count:" + count );

			for (indx = 0; indx < count; ++indx)
			{
				//dbEntity = Selector.Get(indx);
				//dbEntity.Hide();
			}


		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}
}
