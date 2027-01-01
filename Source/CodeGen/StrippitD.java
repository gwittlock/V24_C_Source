// cg.units|combo|Units|Inch|Metric|Inch to Metric|Metric to Inch
// cg.slide_movelarge|combo|Large Part Slide|Off|On
// cg.slide_movesmall|combo|Small Part Slide|Off|On
// cg.xload|dbl|Load X|0.0
// cg.yload|dbl|Load Y|-65.0

import Weng.System.*;
import Weng.Modeler.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.CodeGen.*;
import java.io.*;
import java.util.*;

// 3/12/2003 -- Updated by CG_V15_TO_V16
public class StrippitD implements WengMacro
{
	// When required, this user-defined variable declaration
	// should be moved to the top of this code generator file.
	//    cg.coordinate_mode|combo|Movement|Absolute|Incremental
	
	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Frequently modified variable & constants.

	private final boolean DEBUG = false;
	private final boolean TIME = false;

	private final double RAPID_RATE = 400.;  // ipm

	private boolean m_useSeqNum = true;
	private int m_seqNum = 1;
	private int m_seqNumInc = 1;

	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// The main processing loop.
	//
	public void main()
	{
		Initialize();
		
		int fileStatus = output.Open();

		try
		{
			// ToolReport();

			while ( !clfile.AtEnd() )
			{
				clfile.Read();

				// For debugging purposes ....
				// output.Dump( "  >> record type: " + clfile.RecType() );

				switch ( clfile.RecType() )
				{
				case Clfile.eClampInfo:
					ClampInfo();
					break;
				case Clfile.eStartProgEnd:
					StartProgram();
					break;
				case Clfile.eEndProgEnd:
					EndProgram();
					break;
				case Clfile.eRapid:
					Disengage();
					break;
				case Clfile.eLine:
					m_entity = clfile.Entity();
					Line();
					break;
				case Clfile.eCwArc:
				case Clfile.eCcwArc:
					m_entity = clfile.Entity();
					Arc();
					break;
				case Clfile.eDrillHole:
					m_entity = clfile.Entity();
					Hole();
					break;
				case Clfile.eToolChangeEnd:
					ToolChange();
					break;
				case Clfile.eHoldCommand:
					break;
				case Clfile.eRepoCommand:
					Repo();
					break;
				case Clfile.eDropCommand:
					Drop();
					break;
				case Clfile.eStopCommand:
					Stop();
					break;
				}
			}

			output.Close();
			Finalize();
		}
		catch(Exception e)
		{
			ExceptionPrinter.StackTracePrint(e);
		}
	}

	private void Initialize()
	{
		clfile = new Clfile();
		output = new OutSys();

		ClassVarsInit();
		SymbolsInit();
		G40.Uncond();
		M41.Uncond();
		
		G67.Uncond();
		G175X.Set(0.);
	}

	private void Finalize()
	{
		clfile = null;
		output = null;
	}
  
	private void ToolReport()
	{
		clfile.Read();
		output.Dump ("%");

		// output.Dump (m_Prog );
		output.Dump( "(FILE -- " + CNCFile() + ")" );
		output.Dump( "(------ BEGIN TOOL REPORT ------)" );
		
		while ( !clfile.AtEnd() )
		{
			clfile.Read();
			if (clfile.RecType() == Clfile.eToolChangeEnd)
			{
			    int toolNo = clfile.Int("NC_Code_Number");

				if ( IsValidToolNo( toolNo ) )
				{
					output.Dump( "(" + "TOOL -- " + T.Uncond( toolNo ) + " " + ToolDesc() + ")" );
				}
				else
				{
					Msg.Display( "Error in ToolReport(): Invalid tool number -- " + toolNo );
					// Intentionally cause an exception to stop processing.
					toolNo /= 0;
				}
			}
		}
		
		output.Dump( "(------ END TOOL REPORT ------)" );
		
		clfile.Rewind();
	}

	private void StartProgram()
	{
		Calendar calendar = Calendar.getInstance();
		Date date = calendar.getTime();
		String time = date.toString();
		int day   = calendar.get(java.util.Calendar.DATE);
		int month = calendar.get(java.util.Calendar.MONTH) + 1;
		int year  = calendar.get(java.util.Calendar.YEAR);

		if (DEBUG) output.Dump( "====> StartProgram()" );

		output.Dump( "(" + CNCFile() + ")" );
		output.Dump( "(" + month + "/" + day + "/" + year + ")" );
		output.Dump( "(" + CT.Uncond( clfile.Dbl("length") ) + " SHEET SIZE IN X)" );
		output.Dump( "(" + CT.Uncond( clfile.Dbl("width") ) + " SHEET SIZE IN Y)" );

		output.Dump( "/G69" );
		output.Dump( "/G25 X0.41"
					+ Y.AbsUncond( clfile.Dbl("Thickness" ) )
					+ I.Uncond(20.48)
					+ J.Uncond(0.035) );

		if (m_xLoad > 0.)
		{
			CondOutput( X.AbsUncond( 80. - m_xLoad ) + Y.AbsUncond( 60. ) + " M75 (LOAD POSITION)" );
			CondOutput( "G92" + X.AbsUncond( 80. ) );
		}
		else
		{
			CondOutput( X.AbsUncond( 80. ) + Y.AbsUncond( 60. ) + " M75" );
		}
	}

	private String Rapid( double xe, double ye, boolean force )
	{
		String block = "";

		m_engaged = false;

		if ( X.Delta( xe ) || Y.Delta( ye ) )
		{
			if ( m_incr )
				block = G00.Uncond() + X.IncrUncond( xe ) + Y.IncrUncond( ye );
			else
				block = G00.Uncond() + X.AbsUncond( xe ) + Y.AbsUncond( ye );
		}

		return block;
	}

	private void Line()
	{
		double xe = clfile.Xe() * m_cf;
		double ye = clfile.Ye() * m_cf;

		Engage();

		if ( X.Delta( xe ) || Y.Delta( ye ) )
		{
			Line line = clfile.Line( );
			
			if (DEBUG) output.Dump( "====> Line()" );

			if ( m_incr )
				CondOutput( G01.Uncond() + X.IncrUncond( xe ) + Y.IncrUncond( ye ) );
			else
				CondOutput( G01.Uncond() + X.AbsCond( xe ) + Y.AbsCond( ye ) );

			m_time += (line.ArcLen( ) / Feedrate());
		}
	}

	private void Arc()
	{
		double xs = clfile.Xs() * m_cf;
		double ys = clfile.Ys() * m_cf;
		double xe = clfile.Xe() * m_cf;
		double ye = clfile.Ye() * m_cf;
		double xc = clfile.Xc() * m_cf;
		double yc = clfile.Yc() * m_cf;

		Arc arc = clfile.Arc();

		Engage();
			
		if (DEBUG) output.Dump( "====> Arc()" );

		if ( m_incr )
		{
			CondOutput( ARC.Cond( clfile.RecType() ) +
						X.IncrUncond( xe ) + Y.IncrUncond(ye ) +
						I.Uncond( xc - xs ) + J.Uncond( yc - ys ) );
		}
		else
		{
			CondOutput( ARC.Cond( clfile.RecType() ) +
						X.AbsUncond( xe ) + Y.AbsUncond(ye ) +
						I.Uncond( xc - xs ) + J.Uncond( yc - ys ) );
		}

    	m_time += (arc.ArcLen( ) / Feedrate());
	}

	private void Hole()
	{
		double xe = clfile.Xe() * m_cf;
		double ye = clfile.Ye() * m_cf;

		if ( X.Delta( xe ) || Y.Delta( ye ) )
		{
			double dx, dy;
			
			Point ps = new Point( X.Curr(), Y.Curr(), 0. );
			Point pe = new Point( xe, ye, 0. );

			boolean avoided = ConditionalClampsAvoid( ps, pe );

			if (DEBUG) output.Dump( "====> Hole()" );

			if (m_currToolNo != m_nextToolNo)
			{
				CondOutput( G68.Cond()
							+ X.AbsUncond( xe )
							+ Y.AbsUncond( ye )
							+ T.Uncond( m_nextToolNo )
							+ F.Uncond( Feedrate() ) );

				CondOutput( m_toolComment );

				m_currToolNo = m_nextToolNo;
			}
			else
			{
				CondOutput( G68.Cond()
							+ X.AbsCond( xe )
							+ Y.AbsCond( ye )
							+ F.Cond( Feedrate() ) );
			}

			// approximate (does not account for clamp avoidance)
			dx = pe.X() - ps.X();
			dy = pe.Y() - ps.Y();
    		m_time += (Math.sqrt( dx*dx + dy*dy ) / RAPID_RATE);

			++m_hits;
			m_time += 0.012; //.25 = 15 seconds
			ConditionalSlugsDump();
		}
	}

	private void EndProgram()
	{
		double dx = Model.DoubleGet("length");
		double dy = Model.DoubleGet("width");
							 
		if (DEBUG) output.Dump( "====> EndProgram()" );
		
		if ( HaveClamps() )
		{
			if (((110. - m_clamp[1].Xmin()) > dx) || (dy < 14.))
			{
				CondOutput( G67.Uncond() );
			}
			else  // TODO?  Some ugly, poorly understood conditional statement
			{
				double xp, yp;
				
				// xp = m_clamp[2].Xmin() - ???;  // TODO
				xp = 0.;
				if (xp < 23.)
					xp = 23.;
					
				yp = ((dy > 27.) ? ((dy / 2) - 9.) : (dy - 10.));
				
				CondOutput( G67.Uncond()
							+ X.AbsUncond( xp )
							+ Y.AbsUncond( yp )
							+ F.Uncond( Feedrate() ) );
							
				CondOutput( X.AbsUncond( xp ) + " M74 F075" );  // TODO
				CondOutput( "G67 Y58.0 F200" );
				CondOutput( X.AbsUncond( dx - 110. ) );  // TODO
				CondOutput( "Y60.0 M74" );
			}
		}
		else
		{
			CondOutput( G67.Uncond() );
		}
		
		
		if (TIME) CondOutput( "(CYCLE TIME " + CT.Uncond(m_time) + " MIN)" );
		
		output.Dump( "( *** END OF FILE *** )" );
	}

	private void ToolChange()
	{
		m_nextToolNo = clfile.Int("NC_Code_Number");
		
		if (DEBUG) output.Dump( "====> ToolChange()" );

		if ( IsPunchTool() )
		{
			m_toolComment = ( " ( " + T.Uncond( m_nextToolNo ) + " -- " + ToolDesc() + " )" );
		}
		else
		{
			m_toolComment = " ( BURNER )";
		}
	}

	private void Engage()
	{
		if ( !m_engaged )
		{
			double dx, dy;
			
			Point ps = new Point( X.Curr(), Y.Curr(), 0. );
			Point pe = PointNext( m_entity );
	
			boolean avoided = ConditionalClampsAvoid( ps, pe );
			
			if (DEBUG) output.Dump( "====> Engage()" );
			
			if ( IsPunchTool() )
			{
				CondOutput( Rapid( pe.X(), pe.Y(), false ) );
			}
			else
			{
				// Assume some type of burner.
				int cutside = clfile.Int( "cutside" );

				if (m_currToolNo != m_nextToolNo)
				{
					CondOutput( G67.Cond() );
				}

				CondOutput( " G64"
							+ X.AbsUncond( pe.X() )
							+ Y.AbsUncond( pe.Y() )
							+ M66.Uncond()
							+ M68.Uncond() );

				if (m_currToolNo != m_nextToolNo)
				{
					CondOutput( m_toolComment );

					m_currToolNo = m_nextToolNo;
				}

				if (cutside != 0)
				{
					double xs = clfile.Xs() * m_cf;
					double ys = clfile.Ys() * m_cf;
	
					int doff = clfile.Int("doff");
	
					CondOutput( " G04 G66" + F.Uncond( 60. ) );
	
					// Activate cutter compensation.
					CondOutput( G01.Uncond()
								+ COMP.Uncond( cutside )
								+ X.AbsCond( xs )
								+ Y.AbsCond( ys )
								+ F.Uncond( Feedrate() ) );
				}
			}

			// approximate (does not account for clamp avoidance)
			dx = pe.X() - ps.X();
			dy = pe.Y() - ps.Y();
    		m_time += (Math.sqrt( dx*dx + dy*dy ) / RAPID_RATE);
			
			m_engaged = true;
		}
	}
	
	private void Disengage()
	{
		if ( m_engaged )
		{
			DbCurve dbCurve = DbCurve.DbCurve( m_entity );
			
			Point pe = dbCurve.EndPt();
			UnitVec2d tan = dbCurve.EndTan();

			double trad = 0.5 * clfile.Dbl( "Diameter" );
			
			if (DEBUG) output.Dump( "====> Disengage()" );
			
			CondOutput( G01.Uncond()
						+ G40.Uncond()
						+ X.AbsCond( pe.X() + (trad * tan.X()) )
						+ Y.AbsCond( pe.Y() + (trad * tan.Y()) ) );

			CondOutput( G00.Uncond() + M67.Uncond() );
			
			m_engaged = false;
		}
	}

	// From SmartCAM ...
	// @ROLLERS
	// #IF(#CLAMP3>#SHEETX,AND #SHEETY>16.5,AND #SHEETY<26.25)<#EVAL(#YPOS=7.5)>
	// #IF(#CLAMP3>#SHEETX,AND #YPOS<=12.375,AND #SHEETY>=26.25)<#EVAL(#YPOS=7.5)>
	// #IF(#CLAMP3>#SHEETX,AND #YPOS>12.375,AND #SHEETY>=26.25)<#EVAL(#YPOS=18.0)>
	private double Rollers()
	{
		double yval = 0.;
		
		if ( HaveClamps() )
		{
			double dx = Model.DoubleGet("length");
			double dy = Model.DoubleGet("width");

			if (m_clamp[2].Xmin() > dx)
			{
				if ((dy > 16.5 && dy < 26.25) || (Y.Curr() <= 12.375 && dy >= 26.35))
				{
					yval = 7.5;
				}
				else if (Y.Curr() > 12.375 && dy >= 26.35)
				{
					yval = 18.;
				}
			}
		}
		
		return yval;
	}

	private boolean IsValidToolNo( int toolNo )
	{
		//toolNo %= 100;
		
		//return (toolNo > 0 && toolNo < 16);
		return true;  // TODO
	}

	private boolean IsPunchTool()
	{
		int type = clfile.Int( "Type_ID" );
		return IsPunchTool( type );
	}
	
	private boolean IsPunchTool( int type )
	{
		return ((type >= Const.ROUND && type <= Const.KEYHOLE) || type == Const.HEXAGON);
	}

	private void ConditionalSlugsDump()
	{
		if (m_hits < m_maxHits)
			return;
			
		if (DEBUG) output.Dump( "====> ConditionalSlugsDump()" );

		CondOutput( "M20(SLUG DUMP AFTER " + m_hits + " HOLES)" );

		m_hits = 0;
	}

	private String PressureCode( int toolNo )
	{
		String mcode = "";

		if (toolNo == 313 || toolNo == 314 || toolNo == 315)
		{
			mcode = M41.Cond();
		}
		else
		{
			//int type = clfile.Int( "Type_ID" );

			//if (type == Const.FORMING)//( IsPunchTool( type ) )
			//	mcode = M41.Cond();
			//else if (type == Const.SCRIBE ||
			//	 type == Const.POWDER_MARK ||
			//	 type == Const.MARKING)
			//	mcode = M40.Cond();
		}

		return mcode;
	}

	private String ToolDesc()
	{
		String toolDesc = "";
		String sval = clfile.Str( "Description" ).toUpperCase();
		if (sval.length() > 0)
			toolDesc = sval;
		return toolDesc;
	}

	private String CNCFile()
	{
		String CNCFileName = "VIEWER";
		String CNCFile = output.Path();
		if (CNCFile != null)
		{
			int PeriodPos = CNCFile.lastIndexOf('.');
			int SlashPos = CNCFile.lastIndexOf('\\') + 1;
			if (SlashPos >= 0 && PeriodPos > SlashPos)
				CNCFileName = CNCFile.substring(SlashPos,PeriodPos);
		} 	 
		return CNCFileName.toUpperCase();
	}

	private String SeqNum()
	{
		String buf = "";

		if ( m_useSeqNum )
		{
			buf = N.Uncond( m_seqNum ) + "";
			m_seqNum += m_seqNumInc;
		}

		return buf;
	}

	private void CondOutput( String block )
	{
		if (block.length() > 0)
			output.Dump( SeqNum() + block );
	}

	private void Repo()
	{
		// NOTE: In this case, clfile.Xe() is an incremental distance
		// as extracted from the @REPO attribute 'x' parameter.

		if (DEBUG) output.Dump( "====> Repo()" );

		int repo = clfile.Int( "repo" );
		double repoLocation = clfile.Xe();
		double delta = repoLocation - G175X.Curr();
		
		CondOutput("(REPOSITION TO FOLLOW)");
		CondOutput( G175X.IncrUncond( repoLocation ) + "Y-.05" );

		ClampUpdate( m_clamp[0], delta ); 
		ClampUpdate( m_clamp[1], delta );  	

		if (DEBUG)
		{
			output.Dump( "clamp1 xmin:" + m_clamp[0].Xmin() + " ymin:" + m_clamp[0].Ymin()
						+ " xmax:" + m_clamp[0].Xmax() + " ymax:" + m_clamp[0].Ymax() );
			output.Dump( "clamp2 xmin:" + m_clamp[1].Xmin() + " ymin:" + m_clamp[1].Ymin()
						+ " xmax:" + m_clamp[1].Xmax() + " ymax:" + m_clamp[1].Ymax() );
		}
	}
	
	private void Drop()
	{
		if (DEBUG) output.Dump( "====> Drop()" );
		
		if ( clfile.Dbl( "dx" ) < 7.0  && m_slidemovesmall == 1)
		{
			CondOutput("(SLIDE MOVE TO FOLLOW)");
			output.Dump( SeqNum() + G01.Uncond() + X.AbsCond( X.Curr() + 7.00 ) + "F400." );				
		}                         
		CondOutput( "M80" );
		CondOutput( "M01" );
		
	}
	
	private void Stop()
	{
		if (DEBUG) output.Dump( "====> Drop()" );

		if ( clfile.Dbl( "dx" ) > 15.0 && m_slidemovelarge == 1) 
		{
			CondOutput("(SLIDE MOVE TO FOLLOW)");
			output.Dump( SeqNum() + G01.Uncond() + X.AbsCond( X.Curr() + 7.00 ) + "F400." );				
		}
		
		CondOutput( "M00" );
	}

	private boolean HaveClamps()
	{
		return (m_clamp[0] != null && m_clamp[1] != null);
	}


	private void ClampInfo()
	{
		DbEntity	zone;
		String		attribName;
		double		lldx, lldy;
		double		trdx, trdy;
		double		xclamp, yclamp;
		double		width;
		int			count, indx;
		
		zone = clfile.Entity();
		count = zone.IntGet("_clamp_num");
		if (count < 1)
			return;
		
		if (DEBUG) output.Dump("CLAMP INFO");
		
		width = Model.DoubleGet("Width");
		lldx = zone.DoubleGet("_clamp_lldx");
		lldy = zone.DoubleGet("_clamp_lldy");
		trdx = zone.DoubleGet("_clamp_trdx");
		trdy = zone.DoubleGet("_clamp_trdy");
		
		for (indx = 0; indx < count; ++indx)
		{
			m_clamp[indx] = new SafeZone();
			
			attribName = "_clamp" + (indx+1) + "_x";
			xclamp = zone.DoubleGet( attribName );
			
			attribName = "_clamp" + (indx+1) + "_y";
			yclamp = zone.DoubleGet( attribName );
			
			m_clamp[indx].Set(
				xclamp, yclamp,
				(xclamp + lldx), (yclamp + lldy - width),
				(xclamp + trdx), (yclamp + trdy - width) );
		}
	}

	private boolean ConditionalClampsAvoid( Point ps, Point pe )
	{
		boolean avoided = false;

		if ( !HaveClamps() )
			return avoided;  // early exit (not a nested sheet)

		if ( m_clamp[0].Collision( ps, pe, 0. ) ||
			 m_clamp[1].Collision( ps, pe, 0. ) )
		{
			String comment = " (AVOIDING CLAMP)";
			
			if (DEBUG) output.Dump( "====> ConditionalClampsAvoid()" );

			if (ps.Y() > m_clamp[0].Ymin())
			{
				CondOutput( G70.Uncond() + Rapid( ps.X(), m_clamp[0].Ymin(), false ) + comment );
				comment = "";
				avoided = true;
			}

			if (pe.Y() > m_clamp[0].Ymin())
			{
				CondOutput( G70.Uncond() + Rapid( pe.X(), m_clamp[0].Ymin(), false ) + comment );
				avoided = true;
			}
		} 

		return avoided;
	}

	private void ClampUpdate( SafeZone clamp, double repoAmount )
	{
		if ( HaveClamps() )
		{
			double xmin = clamp.Xmin() + repoAmount;
			double ymin = clamp.Ymin();
			double xmax = clamp.Xmax() + repoAmount;
			double ymax = clamp.Ymax();
	
			// NOTE: SafeZone.m_x & SafeZone.m_y are not really used.
			clamp.Set( 0., 0., xmin, ymin, xmax, ymax );
		}
	}

	private Point PointNext( DbEntity dbEntity )
	{
		Point result = new Point();

		if (dbEntity.Type() == Const.HOLE)
		{
			result.Assign(
							(clfile.Xs() * m_cf),
							(clfile.Ys() * m_cf),
							(clfile.Zs() * m_cf) );
		}
		else
		{
			DbCurve dbCurve = DbCurve.DbCurve( dbEntity );
			Point ps = dbCurve.StartPt();

			int cutside = clfile.Int("cutside");
		
			if (cutside == 0)
			{
				result.Assign(
								(ps.X() * m_cf),
								(ps.Y() * m_cf),
								(ps.Z() * m_cf) );
			}
			else
			{
				// Generate a compensation move by engaging the part tangentially.

				UnitVec2d tan = dbCurve.StartTan();
				double trad = 0.5 * clfile.Dbl( "Diameter" );

				double dx = trad * tan.X();
				double dy = trad * tan.Y();
			
				result.Assign(
								((ps.X() - dx) * m_cf),
								((ps.Y() - dy) * m_cf),
								 (ps.Z() * m_cf) );
			}
		}

		return result;
	}

	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Initialization methods
	//

	private void ClassVarsInit()
	{
		// cg.units|combo|Units|Metric to Inch|Inch to Metric|Metric|Inch
		String sval = Model.StringGet("cg.units");
		
		if ( sval.equalsIgnoreCase("Inch") )
		{
			m_metric = false;
			m_cf = 1.0;
		}
		else if ( sval.equalsIgnoreCase("Inch to Metric") )
		{
			m_metric = true;
			m_cf = 25.4;
		}
		else if ( sval.equalsIgnoreCase("Metric") )
		{
			m_metric = true;
			m_cf = 1.0;
		}
		else if ( sval.equalsIgnoreCase("Metric to Inch") )
		{
			m_metric = false;
			m_cf = 1.0 / 25.4;
		}

		// cg.coordinate_mode|combo|Movement|Absolute|Incremental
		//    sval = clfile.Str( "cg.coordinate_mode" );
		//    m_incr = ((sval.compareToIgnoreCase("Incremental") == 0) ? 1 : 0);
		m_incr = false;

		// cg.slide_movesmall|combo|Small Part Slide|Off|On
		sval = clfile.Str( "cg.slide_movesmall" ).trim();
		m_slidemovesmall = ((sval.compareToIgnoreCase("On") == 0) ? 1 : 0);

		// cg.slide_movelarge|combo|Large Part Slide|Off|On
		sval = clfile.Str( "cg.slide_movelarge" ).trim();
		m_slidemovelarge = ((sval.compareToIgnoreCase("On") == 0) ? 1 : 0);

		// cg.xload|double|Load X|0.0
		// cg.yload|double|Load Y|0.0
		m_xLoad = clfile.Dbl( "cg.xload" );
		m_yLoad = clfile.Dbl( "cg.yload" );

		m_clamp = new SafeZone[2];
		m_clamp[0] = null;
		m_clamp[1] = null;
		
		m_engaged = false;
	}

	private int Feedrate()
	{
		// return clfile.Int( "feed" );
		return 200;
	}

	private void SymbolsInit()
	{
		// For reference:
		//     AddrFmt( addr, nzSign, nzLeadZeros, nzAbscissa, nzDecimal,
		//                nzTrailZeros, nzMantissa, zFormat) 

        if ( m_metric )
		{
			X = new DimAddr(  " X", 5, 1, 4, 1, 1, 3, "0.0" );
			Y = new DimAddr(  " Y", 5, 1, 4, 1, 1, 3, "0.0" );
			I = new MiscAddr( " I", 5, 1, 4, 1, 0, 3, "0.0" );
			J = new MiscAddr( " J", 5, 1, 4, 1, 0, 3, "0.0" );
			G175X = new DimAddr(  " G175X", 6, 1, 4, 1, 1, 3, "0" );
		}
		else
		{
			X = new DimAddr(  " X", 5, 1, 3, 1, 1, 4, "0.0" );
			Y = new DimAddr(  " Y", 5, 1, 3, 1, 1, 4, "0.0" );
			I = new MiscAddr( " I", 5, 1, 3, 1, 0, 4, "0.0" );
			J = new MiscAddr( " J", 5, 1, 3, 1, 0, 4, "0.0" );
			G175X = new DimAddr(  " G175X", 6, 1, 3, 1, 1, 4, "0" );
		}

		N = new MiscAddr( "", 0, 0, 4, 0, 0, 0, "0" );
		T = new MiscAddr( " T", 0, 0, 3, 0, 0, 0, "0" );
		D = new MiscAddr( " D", 0, 0, 2, 0, 0, 0, "00" );
		F = new MiscAddr( " F", 0, 0, 5, 1, 0, 0, "0" );
		CT = new MiscAddr( "", 5, 0, 5, 1, 0, 2, "0" );


		UNITS  = new Group( null );
		ABSINC = new Group( null );
		COMP   = new Group( null );
		TOR   = new Group( null );

		PRESS  = new Group( null );
		STOP   = new Group( null );
		PUNCH  = new Group( null );
		HEAD   = new Group( null );
		MOTION = new Group( null );
		LINEAR = new Group( MOTION );
		ARC    = new Group( MOTION );

		G00 = new Symbol( LINEAR, " G00", Clfile.eRapid );
		G01 = new Symbol( LINEAR, " G01", Clfile.eLine );
		G02 = new Symbol( ARC,    " G02", Clfile.eCwArc );
		G03 = new Symbol( ARC,    " G03", Clfile.eCcwArc );

		G40 = new Symbol( COMP,   " G40",  0 );	// off
		G41 = new Symbol( COMP,   " G41",  1 );	// left
		G42 = new Symbol( COMP,   " G42", -1 );	// right

		G67 = new Symbol( PUNCH,  " G67",  0 );	// PUNCH OFF
		G68 = new Symbol( PUNCH,  " G68",  1 );	// PUNCH ON

		G70 = new Symbol( UNITS,  " G70",  0 );	// inch
		G71 = new Symbol( UNITS,  " G71",  1 );	// metric

		G90 = new Symbol( ABSINC, " G90",  0 );	// absolute
		G91 = new Symbol( ABSINC, " G91",  1 );	// incremental

		M00 = new Symbol( STOP,   " M00",  0 );	// hard stop
		M01 = new Symbol( STOP,   " M01",  1 );	// optional stop

		M40 = new Symbol( PRESS,  " M40",  0 );	// marking 

		M41 = new Symbol( PRESS,  " M41 (PRESSURE MODE ON)",  1 );	// forming pressure
		M42 = new Symbol( PRESS,  " M42 (PRESSURE MODE OFF)",  2 );	// cancel

		M65 = new Symbol( HEAD,   " M65",  0 );	// HEAD UP
		M66 = new Symbol( HEAD,   " M66",  1 );	// HEAD DOWN

		M67 = new Symbol( TOR,    " M67",  0 );	// BEAM/TORCH OFF
		M68 = new Symbol( TOR,    " M68",  1 );	// BEAM/TORCH ON
	}

	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Declarations
	//

	Clfile clfile = null;
	OutSys output = null;

	int m_currToolNo = 0;
	int m_nextToolNo = 0;
	String m_toolComment = "";
	
	double m_time = 0;

	boolean	m_incr		= false;
	boolean	m_metric	= false;
	double m_cf			= 1.;		// Units conversion factor

	boolean	m_engaged		= false;
	double	m_xLoad			= 0.0;
	double	m_yLoad			= 0.0;
	double	m_Amps			= 0.0;

	int m_slidemovesmall	= 0;
	int m_slidemovelarge	= 0;             

	int	m_maxHits	= 100;
	int	m_hits		= 0;

	DimAddr  X = null;
	DimAddr  Y = null;
	MiscAddr I = null;
	MiscAddr J = null;
	MiscAddr C = null;
	MiscAddr N = null;
	MiscAddr T = null;
	MiscAddr D = null;
	MiscAddr F = null;
	MiscAddr CT = null;
	DimAddr G175X = null;

	Group UNITS  = null;
	Group ABSINC = null;
	Group TOR  = null;
	Group COMP   = null;
	Group PRESS  = null;
	Group STOP   = null;
	Group PUNCH  = null;
	Group HEAD   = null;
	Group MOTION = null;
	Group LINEAR = null;
	Group ARC    = null;

	Symbol G00 = null;
	Symbol G01 = null;
	Symbol G02 = null;
	Symbol G03 = null;

	Symbol G40 = null;
	Symbol G41 = null;
	Symbol G42 = null;

	Symbol G67 = null;
	Symbol G68 = null;

	Symbol G70 = null;
	Symbol G71 = null;

	Symbol G90 = null;
	Symbol G91 = null;

	Symbol M00 = null;
	Symbol M01 = null;

	Symbol M40 = null;
	Symbol M41 = null;
	Symbol M42 = null;

	Symbol M65 = null;
	Symbol M66 = null;

	Symbol M67 = null;
	Symbol M68 = null;

	DbEntity m_entity = null;

	SafeZone [] m_clamp = null;
}



