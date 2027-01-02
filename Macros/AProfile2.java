
import Weng.System.*;
import Weng.Math.*;
import Weng.Modeler.*;
import Weng.Math.Box3d;
import Weng.Geometry.Point;
import Weng.Geometry.Line;
import Weng.Geometry.Arc;
import java.util.*;
import java.awt.*;
import javax.swing.*;
import java.io.*;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.util.Vector;


public class AProfile2 implements WengMacro
{

	private final boolean DEBUG = false;
	int tabs = 0;
	private final int FALSE  = -1;
	private final int FAILED = -2;

	private final int INT = 2;
	private final int DBL = 3;
	private final int STR = 4;

	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Inner-class definition
	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=

		protected class Param
		{

			Param( String name, int ival )
			{
				m_name = name;
				m_type = INT;
				m_ival = ival;
			}

			Param( String name, double dval )
			{
				m_name = name;
				m_type = DBL;
				m_dval = dval;
			}

			Param( String name, String sval )
			{
				m_name = name;
				m_type = STR;
				m_sval = sval;
			}

			public String Name()	{ return m_name; }
			public int Type()		{ return m_type; }
			public int Ival()		{ return m_ival; }
			public double Dval()	{ return m_dval; }
			public String Sval()	{ return m_sval; }

			private String	m_name;
			private int		m_type;
			private String	m_sval;
			private int 	m_ival;
			private double	m_dval;
		}

	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// End inner-class defintion
	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=

	public void main()
	{
		String DOUBLE_QUOTE = "\"";
		DbProfile dbProfGary;

//		Msg.Display("We are here " );
		ToolFind	tf = new ToolFind();
		DbEntity dbEntity = null;
		DbEntity dbEntityB = null;
		try
		{
			Selector.StateSave();
			Selector.All( false );
			Selector.Profile( true );
			Selector.Line( true );
			Selector.Restrictions( false );
			Selector.AddAll();

			DbProfile dbProfile = null;
			DbFeature dbFeature = null;
//			DbEntity dbEntity = null;
			DbCurve  dbCurve = null;
			DbLine	dbLine = null;
			DbLine	dbLine1 = null;
			DbLine	dbLine2 = null;
			DbTool dbTool = null;
//			DbLine		line5 = null;
			DbLine		line3 = null;
			DbLine		line4 = null;
			DbLine		line5 = null;
			String side;
			int count, indx, type, indxB, indx1, indx2;
			int myEntity1 = 0;

			DbCurve dbCurveA, dbCurveB, dbCurveC;
			DbCurve dbCurveD = null;
			UnitVec2d vecA, vecB;

			dbProfile = ProfileGet();
//		Msg.Display("We are here " );
			double offsetAmt = 0;
			int offsetDirection = 1;
			double sharpAngle = 90;
			double wallAllowance = 0;
			double zLevel = 0;
			int cutSide = 2;
			double len, feed, llen;
			Point midlen;
			double xs =2;
			feed = 20;
			Point ptA, ptB, ptC, ptD;
			String	params;
			String GregDBPath = Registry.REGROOT;
			Point trimS = null;
			Point trimE = null;
			count = dbProfile.Count();
			indx = 0;
			for (indx = 0; indx < count; ++indx)
			{
				//dbEntity = dbProfile.Get( indx );
				//dbCurveA = DbCurve.DbCurve( dbProfile.Get(indx) );
				boolean todo = false;

				dbEntity = dbProfile.Get( indx );
					type = dbEntity.Type();

					switch (type)
					{
						case Const.line:

							break;

						case Const.ARC:

							break;



					}
					if (type == Const.LINE)
					{



						//dbLine = DbLine.DbLine( dbEntity );
						dbCurve = DbCurve.DbCurve( dbEntity);

						ptA = dbCurve.StartPt();
						ptB = dbCurve.EndPt();
						trimS = dbCurve.PtOnCurve((dbCurve.Length()-1)/dbCurve.Length());
						trimE = dbCurve.PtOnCurve(1-(dbCurve.Length()-1)/dbCurve.Length() );
//						Msg.Display("length " + trimS.X() + " trim Y " + trimS.Y());
						dbLine =DbLine.DbLine(dbEntity);				;

						double ang = dbLine.StartTan().Radians()*Const.RAD2DEG;
						ang = ang + 90.0;

						len = dbCurve.Length();
						midlen = dbCurve.MidPt();
						int	nSeqID, LastSeqID;
						dbTool = tf.FindMyTool( len );
//							Msg.Display("tool Length " + dbTool);
						if(dbTool == null)
						{
							dbTool = Model.ToolByStation( 89004 );
						}
						llen = dbTool.DoubleGet("Width");
						if(len > 4.01)
						{



							int My_type = dbTool.IntGet( "Type_ID" );
//							Msg.Display("tool Length " + My_type);
							if(My_type == 16)
							{
								feed = dbTool.DoubleGet("Width") * .85;
							}
							else
							{
								feed = dbTool.DoubleGet("Length") * .85;
							}

//							dbFeature = Toolpath.Profile( dbCurve, dbTool, offsetDirection, wallAllowance, sharpAngle, zLevel);
//							FeedrateApply( dbFeature, feed );

						}

							DbTool curr_layer = new DbTool( "Part_Outline" );
							curr_layer = Model.ToolGet("Part_Outline");
							Model.ActiveToolSet( curr_layer );
//							Portal.Execute("create:Line: action=0, sncs=102, id=0,xs=" + trimS.X() +", ys=" + trimS.Y()+ ", zs=0, len=" + llen + ",ang=" + ang);
//							Portal.Execute("create:Line: action=0, sncs=102, id=0,xs=" + trimE.X() +", ys=" + trimE.Y()+ ", zs=0, len=" + llen + ",ang=" + ang);


							line3 = new DbLine(trimS,ang,llen);//End of line

							line4 = new DbLine(trimE,ang,llen);//start of line

//					        double x1 =line3.StartPt();
//					        double y1 = 121.9785;
//					        double x2 = 414.8398;
//					        double y2 = 535.912;

					 //       Msg.Display("Enter coordinates for Line 2 (x3 y3 x4 y4): ");
//					        double x3 = 107.3463;
//					        double y3 = 436.23;
//					        double x4 = 587.1713;
//					        double y4 = 116.9099;

							dbCurveC = DbCurve.DbCurve(line3);
								//Msg.Display("The DbCurve ID is < " + dbCurveC.Id() + " >");


							int myid = 0;
							int count1 = count;
							String junk;
							indx1 = 0;
							Vector<Integer>	results;
							int rcount;
							results = new Vector<Integer>();
							while (indx1 < count1)
							{
								dbCurveB = DbCurve.DbCurve( dbProfile.Get(indx1) );
								Point pt = Solver.Intersect( dbCurveC, true,dbCurveB, false, false);
								line5 = new DbLine(pt, trimS);

								if(pt != null & line5.Length()< llen & line5.Length() > 0.0 )myid = dbCurveB.Id();
								myid = dbCurveB.Id();
								if(pt != null & line5.Length()< llen & line5.Length() > 0.0 )results.add(dbCurveB.Id());

								line5.Delete( );

//								junk = ("Curve A < " + dbCurveB.Id() + " > curve C <" + dbCurveC.Id() + " > ");
								rcount = results.size();
//								Msg.Display("rcount " + rcount);
								boolean cut = true;
								int indx3 = 0;
								while (indx3 < rcount)
								{
		//							Msg.Display("length " + results.get(indx3));
									if(results.get(indx3) == dbCurve.Id())
									{
										Msg.Display("length " + results.get(indx3));
										cut = false;
										break;
									}

									++indx3;
								}

//								Portal.Execute("Admin:ewm:echo=" + DOUBLE_QUOTE + junk + DOUBLE_QUOTE);

								if(myid != dbCurve.Id())
								{
									Msg.Display("myid " + myid + " curve " + dbCurve.Id());
									dbFeature = Toolpath.Profile( dbCurve, dbTool, offsetDirection, wallAllowance, sharpAngle, zLevel);
									FeedrateApply( dbFeature, feed );
								}
								++ indx1;
							}



//								Msg.Display("myid " +myid);

//							Msg.Display("we are here 2");
//							dbCurveD = new DbCurve(dbCurve);
//						Msg.Display("curve C " + dbCurveC.Id() + " curve D " + dbCurveD.Id());



/*
						else
						{
							double mXs = midlen.X() + 20.0;
							double mYs = midlen.Y() + 30.0;
							double mXe = midlen.X() - 30.0;
							double mYe = midlen.Y() - 20.0;
							Portal.Execute("view:window: sx=" + mXs + ", sy=" + mYs + ", ex=" + mXe + ", ey=" + mYe + ", regen=0");

							len = 4.05;
							dbTool = tf.FindMyTool( len );
							feed = 3.0;
							llen = dbTool.DoubleGet("Width") -.1;
							dbFeature = Toolpath.Profile( dbLine, dbTool, offsetDirection, wallAllowance, sharpAngle, zLevel);
							FeedrateApply( dbFeature, feed );
							Viewer.RefreshView();
	//						Notool.Delete();

							myyesno myyesno = new myyesno();
							myyesno.Execute();

	//						String key = "HKEY_CURRENT_USER\\Software\\WE-CIM\\24.0\\Fabrication\\Main";

							int mybogus = yes();

							String myno = null;
							myno = Registry.StringGet(Registry.REGROOT + "\\Fabrication\\Main", "yesno");
		//					Msg.Display("The yes no is < " + myno  + " >");
		//					myno = Registry.StringGet(key, "yesno");
							Viewer.RefreshView();
		//					Msg.Display(" myno--" + myno);


							if ( myno.equalsIgnoreCase("0"))
							{
								dbFeature.Delete();
								Viewer.RefreshView();

							}

						}


//////////////////////////////////


							DbTool curr_layer = new DbTool( "Part_Outline" );
							curr_layer = Model.ToolGet("Part_Outline");
							Model.ActiveToolSet( curr_layer );
							Portal.Execute("create:Line: action=0, sncs=102, id=0,xs=" + trimS.X() +", ys=" + trimS.Y()+ ", zs=0, len=" + llen + ",ang=" + ang);
						 	//Portal.Execute("Seq:Init:");
		 				    //Portal.Execute("Seq:Iter_init:ID=0");

//		       				nSeqID = Portal.IntGet("id");
//							LastSeqID= -1 ;
//							 while (nSeqID > 0)
//					        {
//					            LastSeqID = nSeqID;
//					        	Portal.Execute("Seq:Iter_Next:");
//					            nSeqID=Portal.IntGet("id");
//					        }

					        Point Spoint = ptB.Relative(90,(llen));

							line3 = new Line2D.Double(Spoint.X(), Spoint.Y(), ptB.X(),ptB.Y());

//							dbCurveB = new DbCurve(line3);
							indx1 = 0;
							int count1 = count;
							while (indx1 < count1)
							{
//								dbEntity = dbProfile.Get( indx + 1 );
								dbCurveB = DbCurve.DbCurve( dbProfile.Get(indx1) );
								ptC = dbCurveB.StartPt();
								ptD = dbCurveB.EndPt();
								dbLine1 = new DbLine.DbLine(ptC.X(),ptC.Y(),ptD.X(), ptD.Y());
//								Portal.Execute("create:Line: action=0, sncs=101, id=0,xs=" + ptD.X() +", ys=" + ptD.Y()+ ", zs=0, xe=" + ptC.X() +", ye=" + ptC.Y()+ ", ze=0");

								Point pt = Solver.Intersect( dbCurveA,dbCurveB);
								line5 = new DbLine(ptC,pt);
								line6 = new Line2D.Double(ptC,pt);
//								Msg.Display("the X Y is  < " + pt.X() + " > " + pt.Y());

								boolean doTheyIntersect = line3.intersectsLine(line4);
//								double length = line4.distance(line5);
								 if(doTheyIntersect)Msg.Display("Intersect " + doTheyIntersect);

									 if(doTheyIntersect)Msg.Display("the X Y is  < " + line5.Length() + " > " );
								++ indx1;
							}

///////////////////////

*/





							if (dbFeature != null)
							{

							}

						Viewer.RefreshView();
					}


				if (type == Const.ARC)
				{


					DbHole	dbHole;
					DbArc dbArc;
					dbArc = DbArc.DbArc( dbEntity );
					dbCurve = DbCurve.DbCurve( dbEntity );
					int dir = dbArc.Dir();
					if(dir == Const.CCW)
					{

							final double TOL = 0.5;
							DbTool	tmp;
							double holeD = dbArc.Radius()*2;
							dbTool = null;
							double tdia = 0;
							int indxA;

							count = Model.EntityCount( Const.TOOL );
							for (indxA = 0; indxA < count; ++indxA)
							{
								tmp = Model.ToolGet(indxA);
								int tltype = tmp.IntGet( "Type_ID" );
								if(tltype == 15)
								{
									tdia = tmp.DoubleGet("Diameter");
									if( Math.abs(holeD - tdia) <= TOL )
									{
										dbTool = tmp;
										break;
									}
								}

							}

							double cpx = dbArc.CenterPt().X();
							double cpy = dbArc.CenterPt().Y();
							dbHole = new DbHole( cpx, cpy, 0., 1.e-1, 0. );
							dbHole.Tool( dbTool );

						}

					if(dir == Const.CW)
					{
						Box3d box = null;
						Arc arc = null;
						double dlradius, tol, xval, yval;
	//					int count, indx, type;
						double rot = 0;
						double twid = 0.0;
						Line line;
						Point cp = null;
						Point sp = null;
						Point ep = null;
						Point mp = null;
						Point Ppoint = null;
						String RadType;
						len = 4.05;
						dbTool = tf.FindMyTool( len );

						int ttype = dbTool.IntGet( "Type_ID" );

						if(ttype == 16)twid = dbTool.DoubleGet("Width");
						else if (ttype == 15)twid = dbTool.DoubleGet("Diameter");

						cp = dbArc.CenterPt();
						ep = dbCurve.EndPt();
						sp = dbCurve.StartPt();
						mp = dbCurve.MidPt();

						line = new Line(cp,ep);

						rot = line.StartTan().Radians()*Const.RAD2DEG;


						Ppoint = ep.Relative(rot,(twid/2));
						xval = Ppoint.X();
						yval = Ppoint.Y();



						dbHole = new DbHole( xval, yval, 0., 1.e-1, 0. );
						dbHole.Tool(dbTool);
						dbHole.DoubleSet( "orient", rot  );

						sp = dbCurve.StartPt();

						line = new Line(cp,sp);

						rot = line.StartTan().Radians()*Const.RAD2DEG;

						Ppoint = sp.Relative(rot,(twid/2));
						xval = Ppoint.X();
						yval = Ppoint.Y();


						dbHole = new DbHole( xval, yval, 0., 1.e-1, 0. );
						dbHole.Tool(dbTool);
						dbHole.DoubleSet( "orient", rot  );

						double hits = 1;


						if(ttype == 16)hits = dbCurve.Length()/2;
						else if (ttype == 15)hits = dbCurve.Length()/1;

						double loops = 1/(hits+2);
						double myLoops = loops;


						while(loops < 1)
						{

							arc = new Arc(ep,sp,cp,1);
							Point arcPt = arc.Point(loops);
							line = new Line(cp,arcPt);

							rot = line.StartTan().Radians()*Const.RAD2DEG;

							Ppoint = arcPt.Relative(rot,(twid/2));
							xval = Ppoint.X();
							yval = Ppoint.Y();

							dbHole = new DbHole( xval, yval, 0., 1.e-1, 0. );
							dbHole.Tool(dbTool);
							dbHole.DoubleSet( "orient", rot  );
							loops = loops + myLoops;

						}
					}

				}
//end arc

//			++indx;
//		Msg.Display("Number of indx " + indx);
			Portal.Execute("view:full:regen=0");
		}

	}

		catch (Exception e)
		{
			Msg.Display("exception end file");
			ExceptionPrinter.StackTracePrint( e );

		}

		Selector.Flush();
		Selector.StateRestore();

//		int Notabs = tabs * 2;
//		Msg.Display("Number of Tabs " + Notabs);
	}


	private void ChkArc(DbEntity ChkArc)
	{

				{


					DbHole	dbHole;
					DbArc dbArc;
					dbArc = DbArc.DbArc( ChkArc );
					dbCurve = DbCurve.DbCurve( ChkArc );
					int dir = dbArc.Dir();
					if(dir == Const.CCW)
					{

							final double TOL = 0.5;
							DbTool	tmp;
							double holeD = dbArc.Radius()*2;
							dbTool = null;
							double tdia = 0;
							int indxA;

							count = Model.EntityCount( Const.TOOL );
							for (indxA = 0; indxA < count; ++indxA)
							{
								tmp = Model.ToolGet(indxA);
								int tltype = tmp.IntGet( "Type_ID" );
								if(tltype == 15)
								{
									tdia = tmp.DoubleGet("Diameter");
									if( Math.abs(holeD - tdia) <= TOL )
									{
										dbTool = tmp;
										break;
									}
								}

							}

							double cpx = dbArc.CenterPt().X();
							double cpy = dbArc.CenterPt().Y();
							dbHole = new DbHole( cpx, cpy, 0., 1.e-1, 0. );
							dbHole.Tool( dbTool );

						}

					if(dir == Const.CW)
					{
						Box3d box = null;
						Arc arc = null;
						double dlradius, tol, xval, yval;
	//					int count, indx, type;
						double rot = 0;
						double twid = 0.0;
						Line line;
						Point cp = null;
						Point sp = null;
						Point ep = null;
						Point mp = null;
						Point Ppoint = null;
						String RadType;
						len = 4.05;
						dbTool = tf.FindMyTool( len );

						int ttype = dbTool.IntGet( "Type_ID" );

						if(ttype == 16)twid = dbTool.DoubleGet("Width");
						else if (ttype == 15)twid = dbTool.DoubleGet("Diameter");

						cp = dbArc.CenterPt();
						ep = dbCurve.EndPt();
						sp = dbCurve.StartPt();
						mp = dbCurve.MidPt();

						line = new Line(cp,ep);

						rot = line.StartTan().Radians()*Const.RAD2DEG;


						Ppoint = ep.Relative(rot,(twid/2));
						xval = Ppoint.X();
						yval = Ppoint.Y();



						dbHole = new DbHole( xval, yval, 0., 1.e-1, 0. );
						dbHole.Tool(dbTool);
						dbHole.DoubleSet( "orient", rot  );

						sp = dbCurve.StartPt();

						line = new Line(cp,sp);

						rot = line.StartTan().Radians()*Const.RAD2DEG;

						Ppoint = sp.Relative(rot,(twid/2));
						xval = Ppoint.X();
						yval = Ppoint.Y();


						dbHole = new DbHole( xval, yval, 0., 1.e-1, 0. );
						dbHole.Tool(dbTool);
						dbHole.DoubleSet( "orient", rot  );

						double hits = 1;


						if(ttype == 16)hits = dbCurve.Length()/2;
						else if (ttype == 15)hits = dbCurve.Length()/1;

						double loops = 1/(hits+2);
						double myLoops = loops;


						while(loops < 1)
						{

							arc = new Arc(ep,sp,cp,1);
							Point arcPt = arc.Point(loops);
							line = new Line(cp,arcPt);

							rot = line.StartTan().Radians()*Const.RAD2DEG;

							Ppoint = arcPt.Relative(rot,(twid/2));
							xval = Ppoint.X();
							yval = Ppoint.Y();

							dbHole = new DbHole( xval, yval, 0., 1.e-1, 0. );
							dbHole.Tool(dbTool);
							dbHole.DoubleSet( "orient", rot  );
							loops = loops + myLoops;

						}
					}

				}
	}
	private void CheckLine(DbEntity ChkLine)
	{

						dbCurve = DbCurve.DbCurve( ChkLine);

						ptA = dbCurve.StartPt();
						ptB = dbCurve.EndPt();
						trimS = dbCurve.PtOnCurve((dbCurve.Length()-1)/dbCurve.Length());
						trimE = dbCurve.PtOnCurve(1-(dbCurve.Length()-1)/dbCurve.Length() );
						dbLine =DbLine.DbLine(ChkLine);				;

						double ang = dbLine.StartTan().Radians()*Const.RAD2DEG;
						ang = ang + 90.0;

						len = dbCurve.Length();
						midlen = dbCurve.MidPt();
						int	nSeqID, LastSeqID;
						dbTool = tf.FindMyTool( len );


						if(dbTool == null)
						{
							dbTool = Model.ToolByStation( 89004 );
						}

						llen = dbTool.DoubleGet("Width");

						if(len > 4.01)
						{

							int My_type = dbTool.IntGet( "Type_ID" );

							if(My_type == 16)
							{
								feed = dbTool.DoubleGet("Width") * .85;
							}
							else
							{
								feed = dbTool.DoubleGet("Length") * .85;
							}


						}

							DbTool curr_layer = new DbTool( "Part_Outline" );
							curr_layer = Model.ToolGet("Part_Outline");
							Model.ActiveToolSet( curr_layer );

							line3 = new DbLine(trimS,ang,llen);//End of line

							line4 = new DbLine(trimE,ang,llen);//start of line

							dbCurveC = DbCurve.DbCurve(line3);


							int myid = 0;
							int count1 = count;
							String junk;
							indx1 = 0;
							Vector<Integer>	results;
							int rcount;
							results = new Vector<Integer>();
							while (indx1 < count1)
							{
								dbCurveB = DbCurve.DbCurve( dbProfile.Get(indx1) );
								Point pt = Solver.Intersect( dbCurveC, true,dbCurveB, false, false);
								line5 = new DbLine(pt, trimS);

								if(pt != null & line5.Length()< llen & line5.Length() > 0.0 )myid = dbCurveB.Id();
								myid = dbCurveB.Id();
								if(pt != null & line5.Length()< llen & line5.Length() > 0.0 )results.add(dbCurveB.Id());

								line5.Delete( );

								rcount = results.size();
//								Msg.Display("rcount " + rcount);
								boolean cut = true;
								int indx3 = 0;
								while (indx3 < rcount)
								{
		//							Msg.Display("length " + results.get(indx3));
									if(results.get(indx3) == dbCurve.Id())
									{
										Msg.Display("length " + results.get(indx3));
										cut = false;
										break;
									}

									++indx3;
								}

//								Portal.Execute("Admin:ewm:echo=" + DOUBLE_QUOTE + junk + DOUBLE_QUOTE);

								if(myid != dbCurve.Id())
								{
									Msg.Display("myid " + myid + " curve " + dbCurve.Id());
									dbFeature = Toolpath.Profile( dbCurve, dbTool, offsetDirection, wallAllowance, sharpAngle, zLevel);
									FeedrateApply( dbFeature, feed );
								}
								++ indx1;
							}

							if (dbFeature != null)
							{

							}

							Viewer.RefreshView();



	}

	private DbProfile ProfileGet()
	{
		DbProfile	theProfile;
		DbProfile	dbProfile;
		double		area, maxarea;
		int			count, indx;

		theProfile = null;
		maxarea = -Const.UNDEFINED;

		count = Selector.Count();
		for (indx = 0; indx < count; ++indx)
		{
			dbProfile = DbProfile.DbProfile( Selector.Get(indx) );
			if (dbProfile != null)
			{
				area = Math.abs( dbProfile.Area() );

				if (area > maxarea)
				{
					maxarea = area;
					theProfile = dbProfile;
					Selector.All( true ); // enable selection of all entity types
					Selector.Profile( false ); // disable selection of lines
					Selector.AddAll(); // selects everything except lines
				}
			}
		}

		return theProfile;
	}

	private void FeedrateApply( DbContainer dbContainer, double feed )
	{
		DbEntity	dbEntity;
		int	count, indx;

		if (dbContainer != null)
		{
			count = dbContainer.Count();
			for (indx = 0; indx < count; ++indx)
			{
				dbEntity = dbContainer.Get(indx);


				if (dbEntity.Type() == Const.FEATURE || dbEntity.Type() == Const.PROFILE )
				{
					FeedrateApply( DbContainer.DbContainer( dbEntity ), feed );
				}
				else
				{
					dbEntity.DoubleSet( "feed", feed );
				}
			}
		}
	}
	private int yes()
	{
			int yes =0;
//	 		yes yes = new yes();

//			yes.Execute();

		return yes;
	}
}


