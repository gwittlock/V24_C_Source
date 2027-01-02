import Weng.System.*;
import Weng.Access.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.Modeler.*;
import java.lang.Math;

//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
// FlipSheet1.java
//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
//
public class FlipSheet1 implements WengMacro
{
	private final boolean DEBUG = false; // Set to "true" to test!
	String DOUBLE_QUOTE = "\"";



	public void main()
	{
		try
		{
			String sReturn;

			bFlipHoless = Model.StringGet("FlipHoles");
			Matwidth = Model.DoubleGet("pe_y");

			int count = Selector.Count();
			int createcnc = Model.IntGet("createcnc");
			int myflipholes = Model.IntGet("flipholes");

			double ps_x = Model.DoubleGet("ps_x");
			double ps_y = Model.DoubleGet("ps_y");
			double pe_x = Model.DoubleGet("pe_x");
			double pe_y = Model.DoubleGet("pe_y");
			double height = Model.DoubleGet("height");
			double clamp1 = Model.DoubleGet("clamp1");
			double clamp2 = Model.DoubleGet("clamp2");


			int cmdID = 0;
			String DOUBLE_QUOTE = "\"";
			if (DEBUG)Msg.Display("The Matwidth Y is < " + Matwidth + " >");

			double Stock_Y = 0;
			String FlipTool = Model.StringGet("FlipTool");
			String cleartool = Model.StringGet("cleartool");
			String thetext = Model.StringGet("Text");
			ShakerTab = new DbTool("cleartool");
			ShakerTab = Model.ToolGet("cleartool");
			myNcCodeNum = ShakerTab.IntGet( "NC_Code_Number" );
			int profid = Model.IntGet("profid");


		if ( bFlipHoless.equalsIgnoreCase("True") )
		{
			FlipHoles();
			Stock_Y=pe_y;
		}
		else
		{



			Selector.AddAll();
			DbEntity dbentity;

			cmd = "Transform:Move: sx=0.0,sy=0.0,sz=0.0"
				 + ",ex=" + 0
				 + ",ey=" + pe_y
				 + ",ez=" + 0
				 + ",copies=0";

			Portal.Execute( cmd );
			Stock_Y=(pe_y*2);
		}

			cmd = "create:command:";

			cmd = cmd +
			" x=" + ps_x +
			",y=" + pe_y +
			",z= 0" +
			",pos=1" +
			",angle=0" +
			",cmd=" + DOUBLE_QUOTE + thetext + DOUBLE_QUOTE;

			Portal.Execute(cmd);
			cmdID = Portal.IntGet("id");

			cmd = "attrib:set: id=" + cmdID + ",name=\"label_size\",val=" + height;
			Portal.Execute(cmd);

			Portal.Execute(
            "model:stockupdate:" +
            " dx=" + Model.DoubleGet("length") +
            ",dy=" + Stock_Y +
            ",dz=" + Model.DoubleGet("thicness") +
            ",wp=" + Model.IntGet("WorkplaneType"));

            double matwidth=Model.DoubleGet("width");
            double matlength=Model.DoubleGet("length");
            double dYpos = 0;
            int 	The_ID, type,count2,indx;

			cmd = "Create:Clamp: num=1" + ",x1=" + clamp1 + ",y1=" + dYpos;
			Portal.Execute(cmd);

			cmd = "Create:Clamp: num=2" + ",x1=" + clamp1 + ",y1=" + dYpos + ",x2=" + clamp2 + ",y2=" + dYpos;
			Portal.Execute(cmd);

			Selector.Flush();


			if(profid > 0)
			{

				Selector.All( true );

				Selector.Profile( true);

				Portal.Execute("selector:filter: encoded=128");
				Portal.Execute("selector:select:id=" + profid );

				count2 = Selector.Count();

				for (indx = 0; indx < count2; ++indx)
				{
					dbLine = DbLine.DbLine( Selector.Get(indx) );
					if (dbLine != null)

					{

						MyStartPt=dbLine.StartPt();
						MyEndPt=dbLine.EndPt();

						if(indx>0)
						{
							if(MyStartPt.X() < myStartX)
							{
								myStartX = MyStartPt.X();
							}

							if(MyEndPt.X() >  myEndX)
							{
								myEndX = MyEndPt.X();
							}

							if(MyStartPt.Y() < myStartY)
							{
								myStartY = MyStartPt.Y();
							}

							if(MyEndPt.Y() >  myEndY)
							{
								myEndY = MyEndPt.Y();
							}

						}
							if(myStartX == 0)
							{
								myStartX=MyStartPt.X();
							}
							if(myEndX == 0)
							{
								myEndX =MyEndPt.X();
							}
							if(myStartY == 0)
							{
								myStartY =MyStartPt.Y();
							}
							if(myEndY == 0)
							{
								myEndY =MyEndPt.Y();
							}
					}


				}

				DbTool	dbTool = null;
				DbTool	tmp;

				int  indxA;

				 count = Model.EntityCount( Const.TOOL );

				for (indxA = 1; indxA < count; ++indxA)
				{

					tmp = Model.ToolGet(indxA);

					if( tmp.StringGet( "Description" ) != null)
					{
						String tldes = tmp.StringGet( "Description" );
						if ( tldes.equalsIgnoreCase(cleartool) )
						{
								tlWidth = tmp.DoubleGet("Width");
								tlLength = tmp.DoubleGet("Length");
								if (tlLength >= Const.UNDEFINED)
								{
									tlLength = tlWidth;
								}

								Model.ActiveToolSet( tmp );
								break;
						}

					}
				}

				double recWidth = (myEndY-myStartY);

				int myid;

				passCount=Math.ceil(recWidth/tlWidth);

				double overlap = (recWidth - tlWidth)/passCount;

				tlLength=(tlLength/2);
				tlWidth = (tlWidth/2);


				ActualStartPT = new Point(myStartX+tlLength,myStartY+tlWidth,0.0);
				ActualEndPT = new Point(myEndX-tlLength,myStartY+tlWidth,0.0);

				dbLine = new DbLine(ActualStartPT,ActualEndPT);
				myid = Portal.IntGet("id");

				Selector.Flush();
				Selector.All( true );

				Selector.Profile( true);
				Selector.Line( true);

				Portal.Execute("selector:filter: encoded=16");
				Portal.Execute("selector:select:id=" + dbLine.Id() );

				cmd = "Transform:Move: sx=0.0,sy=0.0,sz=0.0"
					 + ",ex=" + 0
					 + ",ey=" + overlap
					 + ",ez=" + 0
					 + ",copies=" + (passCount);

				Portal.Execute( cmd );

				Selector.Flush();

				Portal.Execute("selector:select:id=" + (myid + 3) );
				Portal.Execute("selector:select:id=" + (myid + 9) );

				Editor.ReverseSelected();

			 }

			Selector.Flush();

//			Portal.Execute("selector:filter: encoded=1016");
//			Selector.AddAll();
//
//
//          	Portal.Execute("zone:get:_zone_num_2");
//
//			int Zone1ID = Portal.IntGet("id");
//
//			Portal.Execute("Feature:Modify: id=" + Zone1ID + ",selected=1");
//
//			Selector.Flush();
			Viewer.FullView();
			Viewer.RefreshView();

		}


		catch( Exception e )
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}

		private void Initialize()
		{

		}

		private DbFeature WorkzoneGet(int WorkZoneNum)
		{
			String sWorkZoneName = "_repo_zone_" + WorkZoneNum;
			return ( Model.FeatureGet(sWorkZoneName) );
		}

		private void FlipHoles()
		{

			double matlength = Model.DoubleGet("Length");
			double matwidth = Model.DoubleGet("Width");
			double RepoAmt = 0;
			int			Zone2ID;

			Portal.Execute("zone:update:_zone_num=2,_zone_bottom=0,_zone_left=0,_zone_right=0,_zone_top=0,hold_type=0,_hold_x=0,_hold_y=0");

			Viewer.RefreshView();

			Zone2ID = WorkzoneGet(2).Id();

			if (DEBUG)	Msg.Display("The Selected Count is < " + Selector.Count() + " > The Zone ID is < " + Zone2ID+ " >");

			cmd = "Feature:Modify: id=" + Zone2ID + ",selected=1";
			Portal.Execute( cmd );


			//Msg.Display("The flipHoles is < " + bFlipHoless + " > ");
			DbHole dbHoleGetY = DbHole.DbHole( Selector.Get(0) );
			Point pt = dbHoleGetY.CenterPt();
			double HoleY = pt.Y();
			//double MoveToY = Model.DoubleGet("pe_y");


			double FlipY = Matwidth - HoleY;

			if (DEBUG)	Msg.Display("The FlipY Y is < " + FlipY + " >");

			if (DEBUG)Msg.Display("FlipY is < " + FlipY + " > ");


				cmd = "Transform:Move: sx=0.0,sy=" + HoleY + ",sz=0.0"
					 + ",ex=" + 0
					 + ",ey=" + FlipY
					 + ",ez=" + 0
					 + ",copies=0";

				Portal.Execute( cmd );





		//	Portal.Execute("create:command: x=0,y=" + Matwidth + ",z=0,pos=2,angle=0,cmd=" + DUBLE_QUOTE + "FLip Sheet To FInish Holes" + DOUBLE_QUOTE);
			//selector:filter: encoded=64;

		}

	String cmd;
	DbLine dbLine;
	Point ptA;
	Point ptB = null;
	Point ptC;
	Point ptD;
	Point MyStartPt, MyEndPt;
	double myStartX, myStartY, myEndX, myEndY, tlWidth,tlLength,passCount;
	DbTool ShakerTab;
	int myNcCodeNum;
	Point ActualStartPT;
	Point ActualEndPT ;

	String bFlipHoless = Model.StringGet("FlipHoles");
	double Matwidth = Model.DoubleGet("Width");


}
