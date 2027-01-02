// mac.station|int|Dummy Station#|9331
//mac.OrgStation|int|Orginal Station#|331


import Weng.System.*;
import Weng.Modeler.*;
import Weng.Geometry.Point;
import Weng.CodeGen.MiscAddr;


//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
// RepoCmdAttach.java
//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=

public class HolesDup2 implements WengMacro
{
	private final boolean DEBUG = false; // Set to "true" to test!
	double matlength = Model.DoubleGet("Length");
	double matwidth = Model.DoubleGet("Width");

	MiscAddr m_formatter = new MiscAddr( " ", 5, 0, 5, 1, 0, 4, "0" );

	public void main()
	{
		DbFeature dbFeature;
		DbFeature owner,ORG_HOLES,DUP_HOLES;
		DbHole dbHole;
		DbTool dbTool, orgDBTool;
		DbHole DupdbHole;
		int stationNo,CommandID;
		int count, indx;
		double xloc, yloc;
		DbEntity Moo;
		DbCommand CommandText;


		boolean holesWereSelected = false;
		boolean holesWereRetooled = false;

		if (DEBUG) Msg.Display( "HolesRetool.java is running" );

		try
		{
			indx = 0;
			DbCommand dbCommand;
			DUP_HOLES = new DbFeature();
			DUP_HOLES.Name("Duplicated_Holes");

			ORG_HOLES  = new DbFeature();
			ORG_HOLES.Name("ORG_HOLES");

			dupped_Holes_ID = DUP_HOLES.Id();

			//Msg.Display("Duplicated_Holes ID is  :" + dbFeature.Id());

			stationNo = Model.IntGet( "mac.station" );
			dbTool = Model.ToolByStation( stationNo );


			stationNo = Model.IntGet( "mac.OrgStation" );
			orgDBTool= Model.ToolByStation( stationNo );

			//dbHolesDup.Name("Duplicated_Holes");
//			Portal.Execute("zone:update:_zone_num=2,_zone_bottom=10,_zone_left=0,_zone_right=0,_zone_top=0");
//			Portal.Execute("zone:update:_zone_num=3,_zone_bottom=10,_zone_left=0,_zone_right=0,_zone_top=0");
			CreateZone2();

			CreateZone3();
			Portal.Execute( "create:command: x=2,y=10,z=0,pos=2,angle=0,cmd=\"M00\"");
			CommandID=Portal.IntGet("id");

			Selector.Add( Model.EntityGet("PanelSize"));

			count =(Model.EntityCount( Const.COMMAND ));

			dbCommand = Model.CommandGet( indx );
			dbCommand.IntSet( "label_size", 30 );
			dbCommand.Tool(orgDBTool);
			dbCommand.Name("Stop_Command");

			if (dbTool == null)
			{
				Msg.Display( "HolesRetool.java -- Can not locate tool having Station# " + stationNo );
				return;  // early exit
			}

			count = Selector.Count();
			for (indx = 0; indx < count; ++indx)
			{
				dbHole = DbHole.DbHole( Selector.Get(indx) );
				if (dbHole != null)
				{

					ORG_HOLES.Append(dbHole);
					orgDBTool=dbHole.Tool();
					xloc=dbHole.CenterPt().X();
					yloc=dbHole.CenterPt().Y();



					DupdbHole = new DbHole( xloc, yloc, 0., 1.e-1, 0. );

					DUP_HOLES.Append( DupdbHole );

					DupdbHole.Tool(orgDBTool);
					DupdbHole.Color(orgDBTool.Color());
					Portal.Execute("attrib:updatelayer:layer=" + orgDBTool.Id());

				}
			}

					Selector.Flush();
					Selector.Feature( true);
					Selector.Add(DUP_HOLES);
//
//					Selector.All( true );
//					Selector.Restrictions( true );
//
//					Selector.AddAll();

					Portal.Execute("Feature:Modify: id=" + Zone1ID + ",selected=1");

					Selector.Flush();

//
//					Selector.Flush();
//					Selector.Command( true);
//					Selector.Add(dbCommand);
////
////					Selector.All( true );
////					Selector.Restrictions( true );
////
////					Selector.AddAll();
//
//					Portal.Execute("Feature:Modify: id=" + Zone2ID + ",selected=1");
//
//					Selector.Flush();

			Selector.Restrictions( true );
			Selector.All( true );
			//Selector.Sequence( true );
			Selector.AddAll();

			count = Selector.Count();

			Portal.Execute("Feature:Modify: id=" + Zone3ID + ",selected=1");

			Selector.Flush();

			Selector.Add(ORG_HOLES);

						Portal.Execute( "Zone:Get:_zone_num=1");
						int id = 1;
						int name, zone_id;
						Zone1ID = Portal.IntGet("id");


			Portal.Execute("Feature:Modify: id=" + Zone1ID + ",selected=1");

								Selector.Flush();
					Selector.Command( true);
					Selector.Add(dbCommand);
//
//					Selector.All( true );
//					Selector.Restrictions( true );
//
//					Selector.AddAll();

					Portal.Execute("Feature:Modify: id=" + Zone2ID + ",selected=1");

					//Selector.Flush();




					Msg.Display("Process Complete!");


		}
		catch( Exception e )
		{
			ExceptionPrinter.StackTracePrint( e );
			Msg.Display( "HolesDup.java failed." );
		}
	}

		private boolean CreateZone1()
	{
		String		cmd;
		zoneBottom = 0.0;
		zoneLeft = 0.0;
		zoneRight = 0.0;
		zoneTop = 0.0;
		zoneNum = 2;



		Portal.Execute("zone:update:_zone_num=1,_zone_bottom=0,_zone_left=0,_zone_right=0,_zone_top=0");
//		Portal.Execute("zone:update:_zone_num=2,_zone_bottom=" + matwidth
//						+ ",_zone_left=0,_zone_right="
//							+ matlength + ",_zone_top=0,hold_type=0,_hold_x="
//							+ "0_hold_y=" + matwidth/2);
		Zone1ID = Portal.IntGet("id");

		//Msg.Display("CreateZone2 Zone2ID is  :" + Zone2ID);
		//CreatedZone2true;
		return true;
	}


	private boolean CreateZone2()
	{
		String		cmd;
		zoneBottom = 0.0;
		zoneLeft = 0.0;
		zoneRight = 0.0;
		zoneTop = 0.0;
		zoneNum = 2;



		Portal.Execute("zone:update:_zone_num=2,_zone_bottom=0,_zone_left=0,_zone_right=0,_zone_top=0");
//		Portal.Execute("zone:update:_zone_num=2,_zone_bottom=" + matwidth
//						+ ",_zone_left=0,_zone_right="
//							+ matlength + ",_zone_top=0,hold_type=0,_hold_x="
//							+ "0_hold_y=" + matwidth/2);
		Zone2ID = Portal.IntGet("id");

		//Msg.Display("CreateZone2 Zone2ID is  :" + Zone2ID);
		//CreatedZone2true;
		return true;
	}

	private boolean CreateZone3()
	{
		String		cmd;
		zoneBottom = 0.0;
		zoneLeft = 0.0;
		zoneRight = 0.0;
		zoneTop = 0.0;
		zoneNum = 3;

		Portal.Execute("zone:update:_zone_num=3,_zone_bottom=0,_zone_left=0,_zone_right=0,_zone_top=0");

//		Portal.Execute("zone:update:_zone_num=3,_zone_bottom=" + matwidth
//						+ ",_zone_left=0,_zone_right="
//							+ matlength + ",_zone_top=0,hold_type=0,_hold_x="
//							+ "0_hold_y=" + matwidth/2);
		Zone3ID = Portal.IntGet("id");

		//Msg.Display("CreateZone3 Zone3ID is  :" + Zone3ID);
		//CreatedZone2true;
		return true;
	}
		double		zoneBottom;
		double		zoneLeft;
		double		zoneRight;
		double		zoneTop;

		int			zoneNum;
		int			Zone1ID;
		int			Zone2ID;
		int			Zone3ID;
		int dupped_Holes_ID;

}
