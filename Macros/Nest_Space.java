
// mac.sideX|dbl|Border Left-Right Side in|10.0
// mac.sideY|dbl|Border Top-Bottom down|10.0
// mac.clampss|dbl|Clamp Dead zone|72
// mac.start|dcombo|Nest Start|Top|Top|Bottom

import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;
import Weng.Math.*;
import Weng.CodeGen.MiscAddr;
import java.util.LinkedHashSet;
import java.util.Vector;

// 2005.08.25 (PE) -- Puts each selected instance in a
// workzone in the instance selection order..
public class Nest_Space implements WengMacro
{
	private final boolean DEBUG = false;
	int boxcount;
	int boxcountL;
	double pcmaxx = 0;
	double pcminx = 96;
	double pcmaxy = 0;
	double pcminy = 48;
	Vector<Integer>		instanceA;
	Vector<Double>			Xfind;
	Vector<Double>			Yfind;

	public void main()
	{
		DbCommand	dbCommand;
		DbPattern	dbPattern;
		DbEntity	dbEntity;
		DbEntity	dbEntityA = null;
		Box3d		box;
		int			count, indx, indxa, countA;
		int  xcount = 0;
		int  ycount = 0;
		double xbsize = 0.0;
		double ybsize = 0.0;
		double xstart = 0.0;
		double myx = 0.0;
		double myy = 0.0;
		Xfind = new Vector<Double>();
		Yfind = new Vector<Double>();
		Msg.DiagnosticsEnable( DEBUG );
		double sideX = Model.DoubleGet("mac.sideX");
		double sideY = Model.DoubleGet("mac.sideY");
		double clampss = Model.DoubleGet("mac.clampss");
		String start =Model.StringGet("mac.start");

		try
		{


			count = Model.EntityCount( Const.COMMAND ) -1;

			for (indx = 0; indx < count; ++indx)
			{
				dbEntity = Model.CommandGet(indx);
				dbCommand = Model.CommandGet( indx );

				int id = dbEntity.IntGet("patid");

				Point ComPoint = dbCommand.Point();
				double xHandle = ComPoint.X();
				instanceA = new Vector<Integer>();
				double yHandle = ComPoint.Y();

				Xfind.add(xHandle);
				instanceA.add(dbCommand.Id());
				Yfind.add(yHandle);

				countA = Model.EntityCount( Const.PATTERN );

				for (indxa = 0; indxa < countA; ++indxa)
				{
					dbEntityA = Model.PatternGet(indxa);
					if(dbEntityA.Id() == id)
					{

						double deg = dbEntityA.DoubleGet("part_angle")*Const.RAD2DEG;
						myx = dbEntityA.DoubleGet("_label_dx") * 2;
						myy = dbEntityA.DoubleGet("_label_dy") * 2;

					}

				}
//				Msg.Display("Pcmaxx-----1 " + myx);
				if(pcmaxx < myx + xHandle)
				{
					pcmaxx = myx + xHandle;
				}
				if(pcmaxx < xHandle)
				{
					pcmaxx = xHandle;
				}
				if(pcmaxy < myy + yHandle)
				{
					pcmaxy = myy + yHandle;
				}
				if(pcmaxy < yHandle)
				{
					pcmaxy = yHandle;
				}
				if(pcminy > myy + yHandle)
				{
					pcminy = myy + yHandle;
				}
				if(pcminy > yHandle)
				{
					pcminy = yHandle;
				}

			}

			double foundxp = ( Model.DoubleGet( "Length" )-sideX) / pcmaxx;
			double foundyp =  ( Model.DoubleGet( "Width" )-sideY) / pcmaxy;
//			Msg.Display("start " + start);
			if ( start.equalsIgnoreCase( "Top" ) )
			{
				foundyp =  ( Model.DoubleGet( "Width" )-sideY) / (Model.DoubleGet( "Width" )-(pcminy - clampss));
			}

			Selector.All( true );
			Selector.Restrictions( false );
			Selector.AddAll();
//			if(foundyp < 1.08)foundyp = 1;
				count = Model.EntityCount( Const.COMMAND ) -1;


			if ( start.equalsIgnoreCase( "Top" ) )
			{
				//Editor.Scale( 0, ( Model.DoubleGet( "Width" )-pcminy), foundxp, foundyp);
				Editor.Move( 0, -(pcminy - clampss) , 0, 0 );

			}
//			else
//			{
				Editor.Scale( 0, 0, foundxp, foundyp);
//			}
			Selector.Flush();
////////////////////////////////////////////
			count = Model.EntityCount( Const.COMMAND ) -1;
//			Msg.Display("we are here" +count);
			for (indx = 0; indx < count; ++indx)
			{
				dbEntity = Model.CommandGet(indx);
				dbCommand = Model.CommandGet( indx );

//				Msg.Display("Command " + dbEntity.Id());
				int id = dbEntity.IntGet("patid");


				Point ComPoint = dbCommand.Point();
				double xHandle = ComPoint.X();
				instanceA = new Vector<Integer>();
				double yHandle = ComPoint.Y();

				Xfind.add(xHandle);
				instanceA.add(dbCommand.Id());
				Yfind.add(yHandle);




				countA = Model.EntityCount( Const.PATTERN );

				for (indxa = 0; indxa < countA; ++indxa)
				{
					dbEntityA = Model.PatternGet(indxa);
					if(dbEntityA.Id() == id)
					{
						double deg = dbEntityA.DoubleGet("part_angle")*Const.RAD2DEG;
						myx = dbEntityA.DoubleGet("_label_dx") * 2;
						myy = dbEntityA.DoubleGet("_label_dy") * 2;

					}

				}
//				Msg.Display("Pcmaxx-----1 " + myx);
				if(pcmaxx < myx + xHandle)
				{
					pcmaxx = myx + xHandle;
				}
				if(pcmaxx < xHandle)
				{
					pcmaxx = xHandle;
				}
				if(pcmaxy < myy + yHandle)
				{
					pcmaxy = myy + yHandle;
				}
				if(pcmaxy < yHandle)
				{
					pcmaxy = yHandle;

				}
			}

//				Msg.Display("Pcmaxx----end---------2 " + pcmaxx);
//				Msg.Display("Pcmaxy----end---------2 " + pcmaxy);
			Selector.All( true );
			Selector.Restrictions( false );
			Selector.AddAll();
			double movexp = (( Model.DoubleGet( "Length" )-sideX) - pcmaxx) / 2;
			double moveyp =  (( Model.DoubleGet( "Width" )-sideY) - pcmaxy) / 2;

			Editor.Move( movexp, moveyp, 0, 0 );
			Selector.Flush();

//			Msg.Display("owner count -----" + Selector.Count());
		}

		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}


	private int	m_count;
}
