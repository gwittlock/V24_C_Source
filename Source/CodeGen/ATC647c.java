// cg.units|combo|Units|Inch|Metric|Inch to Metric|Metric to Inch
// cg.slide_movelarge|combo|Large Part Slide|Off|On
// cg.slide_movesmall|combo|Small Part Slide|Off|On
// cg.torch_intensity|combo|Torch Intensity|M17
// cg.Doff|str|Doff|01


import Weng.System.*;
import Weng.Modeler.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.CodeGen.*;
import java.io.*;
import java.util.*;
import Weng.Access.*;

// ATC661 HAS AN OPTIONAL DRILL/TAP SERVO-CONTROL && WHEN THE SERVO-CONTROL
// IS USED THE STATIONS FOR TAPS AND DRILLS NEED TO BE SPECIFIED WITH NUMBERS
// GREATER THAN 400.
//
// 3/12/2003 -- Updated by CG_V15_TO_V16
public class ATC647c implements WengMacro
{
	// When required, this user-defined variable declaration 
	// should be moved to the top of this code generator file.
	//    cg.coordinate_mode|combo|Movement|Absolute|Incremental
	
	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Frequently modified variable & constants.

	private final boolean DEBUG = false;

	private final double DELTA = 1. / 60.;   // 1 second
	private final double RAPID_RATE = 400.;  // ipm

	private boolean m_useSeqNum = true;
	private int m_seqNum = 1;
	private int m_seqNumInc = 2;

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
					Line();
					break;
				case Clfile.eCwArc:
				case Clfile.eCcwArc:
					Arc();
					break;
				case Clfile.eDrillHole:
					Hole();
					break;
				case Clfile.eToolChangeEnd:
					ToolChange();
					break;
				case Clfile.eHoldCommand:
					// CondOutput( G54.Uncond() + G00.Uncond() + G70.Uncond() + X.AbsUncond( clfile.Xe() ) + Y.AbsUncond( -clfile.Ye() ) );
					break;
				case Clfile.eRepoCommand:
					// Repo();
					break;
				case Clfile.eDropCommand:
					// TODO: Generate a slide move as required.
					// CondOutput( "****** DX<" + clfile.Dbl( "dx" ) + ">" );
					
					CondOutput( "M18" );

					if ( clfile.Dbl( "dx" ) < 7.0  && m_slidemovesmall == 1)
					{
						CondOutput("(SLIDE MOVE TO FOLLOW)");
						output.Dump( SeqNum() + G01.Uncond() + X.AbsCond( X.Curr() + 7.00 ) + "F400." );				
					}                         

					CondOutput( "G39" );
					break;
				case Clfile.eStopCommand:

					CondOutput( "M18" );
					
					// CondOutput( "****** DX<" + clfile.Dbl( "dx" ) + ">" );
					if ( clfile.Dbl( "dx" ) > 15.0 && m_slidemovelarge == 1) 
					{
						CondOutput("(SLIDE MOVE TO FOLLOW)");
						output.Dump( SeqNum() + G01.Uncond() + X.AbsCond( X.Curr() + 7.00 ) + "F400." );				
					}

					CondOutput( "G39" );
					CondOutput( "G00M00" );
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
		
		ClampsInit();
	}

	private void Finalize()
	{
		clfile = null;
		output = null;
	}

	private void ToolReport()
	{
		int [] toolNos = new int[50];
		int indx, count = 0;
		
		clfile.Read();
		ProgNum.LimitsSet( 1000, 9000 );

		output.Dump(" ");
		output.Dump("O" + ProgNum.NextGet());
		output.Dump( "(------ BEGIN TOOL REPORT ------)" );

		while ( !clfile.AtEnd() )
		{
			clfile.Read();
			if (clfile.RecType() == Clfile.eToolChangeEnd)
			{
			    int toolNo = clfile.Int("NC_Code_Number");

				if ( IsValidToolNo( toolNo ) )
				{
					for (indx = 0; indx < count; ++indx)
					{
						if (toolNo == toolNos[indx])
							break;
					}
					
					if (indx >= count)
					{
						toolNos[count] = toolNo;
						++count;

						output.Dump( "(TOOL -- " + T.Uncond( toolNo ) + " " + ToolDesc() + ")" );
					}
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

		int nextToolNo = NextToolNo();
		
		if (DEBUG) output.Dump( "====> StartProgram()" );

		output.Dump( "%" );
		CondOutput( ",G36,X,-12" );
		CondOutput( "G39G70G90M42" );
	}

	private String Rapid( double xs, double ys, boolean force )
	{
		String block = "";

		m_engaged = false;

		if ( X.Delta( xs ) || Y.Delta( ys ) )
		{
			if ( m_incr )
				block = G00.Uncond() + X.IncrUncond( xs ) + Y.IncrUncond( ys );
			else
				block = G00.Uncond() + X.AbsUncond( xs ) + Y.AbsUncond( ys );
		}

		return block;
	}

	private void Line()
	{
		double xe = clfile.Xe() * m_cf;
		double ye = clfile.Ye() * m_cf;

		Line line = clfile.Line( ); 
		m_time += (line.ArcLen( ) / Feedrate()); 

		Engage();

		if ( X.Delta( xe ) || Y.Delta( ye ) )
		{
			String block;

			if (DEBUG) output.Dump( "====> Line()" );
			
			if ( m_incr )
				block = G01.Cond() + X.IncrUncond( xe ) + Y.IncrUncond( ye );
			else
				block = G01.Cond() + X.AbsUncond( xe ) + Y.AbsUncond( ye );

			if (COMP.Symbol() != G40 && clfile.Entity().IsLeadOut())
				block += (G40.Uncond() + D.Uncond(0));

			CondOutput( block );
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
        	m_time += (arc.ArcLen( ) / Feedrate()); 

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
	}

	private void Hole()
	{
		double xe = clfile.Xe() * m_cf;
		double ye = clfile.Ye() * m_cf;
		double z = clfile.Depth() * m_cf;


		if ( X.Delta( xe ) || Y.Delta( ye ) )
		{
			String block;

			Point ps = new Point( X.Curr(), Y.Curr(), 0. );
			Point pe = new Point( xe, ye, 0. );

			boolean avoided = ConditionalClampsAvoid( ps, pe );

			if (DEBUG) output.Dump( "====> Hole()" );

			if ( IsPunchTool() )
			{
				CondOutput( M75.Cond() );

				block = X.AbsUncond( xe ) + Y.AbsUncond( ye );
				if ( AutoIndex() )
					block += C.Cond( IndexAngle() );

				CondOutput( block );

				++m_hits;
				m_time += 0.012; //.25 = 15 seconds
				ConditionalSlugsDump();
			}
			else
			{
				block = X.AbsUncond( xe ) + Y.AbsUncond( ye );

				// drill/tap/scribe ?  // TODO
				//CondOutput( G81.Cond() + X.AbsUncond( xe ) + Y.AbsUncond( ye ) + Z.AbsCond( clfile.Depth() ) + R.Cond( zReturn() ) + F.Cond( Feedrate() ) );
				CondOutput( (block) );

				m_time += 0.6; //.25 = 15 seconds
			}
		}
	}

	private void EndProgram()
	{
		String unloadPosition = (( m_metric )
								 ? X.AbsUncond(3048.0) + Y.AbsUncond(-1612.9)
								 : X.AbsUncond(120.0) + Y.AbsUncond(-63.5));
		
		if (DEBUG) output.Dump( "====> EndProgram()" );

		Disengage();

		CondOutput( "G39" );
		CondOutput( "G00M00" );
		CondOutput( "G00X53.0Y48.0" );
		CondOutput( "M99" );
		CondOutput( "G00X40.0Y48.0M02" );
	//	CondOutput( "(Cycle Time" + CT.Uncond(m_time * .9) + " Min.)" );
	//	CondOutput( " " );
	//	CondOutput( "M30" );
		output.Dump( "%" );
	}

	private void ToolChange()
	{
		String block;

		double xs = clfile.Xs() * m_cf;
		double ys = clfile.Ys() * m_cf;

		int nextToolNo = NextToolNo();
		int toolNo = clfile.Int( "NC_Code_Number" );

		m_currToolNo = ToolNo();

		if (DEBUG) output.Dump( "====> ToolChange()" );

		CondOutput( "G00X-3.0Y24.0" + T.Uncond( m_currToolNo ) + "M06" + "M87" );

		if ( IsPunchTool() || IsDrill() || IsTap())
		{
			CondOutput( G00.Uncond() + X.AbsUncond(xs) + Y.AbsUncond(ys) + OffsetCode() );
		}

		CondOutput( PressureCode( m_currToolNo ) );

		m_currToolNo = nextToolNo;
		
		m_time += 0.120; //.25 = 15 seconds
	}

	private void Engage()
	{
		if ( !m_engaged )
		{
			String block;
	
			double xs = clfile.Xs() * m_cf;
			double ys = clfile.Ys() * m_cf;
	
			double xe = clfile.Xe() * m_cf;
			double ye = clfile.Ye() * m_cf;
	
			Point ps = new Point( X.Curr(), Y.Curr(), 0. );
			Point pe = new Point( xs, ys, 0. );
	
			boolean avoided = ConditionalClampsAvoid( ps, pe );
	
			if (DEBUG) output.Dump( "====> Engage()" );
	
			// Assume some type of burner.
			int compSide = clfile.Int( "cutside" );
			CondOutput( "G36" );
			CondOutput( OffsetCode() + Rapid( xs, ys, false ) + "M85" );
	
			block = G01.Cond() + X.AbsUncond( xe ) + Y.AbsUncond( ye ) + F.Cond( Feedrate() ) + m_torchCode;
	
			if (compSide != 0)
			{
				int doff = clfile.Int( "doff" );
				block += COMP.Uncond( compSide ) + "D" +  m_Doff ;
			}
	
			CondOutput( block );
	
			m_engaged = true;
		}
	}
	
	private void Disengage()
	{
		if ( m_engaged )
		{
			if (DEBUG) output.Dump( "====>Disengage()" );

			CondOutput( "M18" );  // turn off torch
			
			m_engaged = false;
		}
	}

	private boolean IsValidToolNo( int toolNo )
	{
		return (toolNo > 0);
	}

	private boolean IsPunchTool()
	{
		int type = clfile.Int( "Type_ID" );
		return IsPunchTool( type );
	}
	
	private boolean IsPunchTool( int type )
	{
		return (type >= Const.ROUND && type <= Const.HEXAGON);
	}

	private boolean IsDrill()
	{
		int type = clfile.Int( "Type_ID" );
		return IsDrill( type );
	}
	
	private boolean IsDrill( int type )
	{
		return ( type == Const.DRILL );
	}
	private boolean IsTap()
	{
		int type = clfile.Int( "Type_ID" );
		return IsTap( type );
	}
	
	private boolean IsTap( int type )
	{
		return ( type == Const.TAP );
	}
	private boolean IsBurner()
	{
		int type = clfile.Int( "Type_ID" );
		return IsBurner( type );
	}

	private boolean IsBurner( int type )
	{
		return ( type == Const.BURNER );
	}

	private boolean AutoIndex()
	{
		boolean autoIndex = ((clfile.Int( "auto_index" ) == 1) ? true : false);

		if ( autoIndex )
		{
			int type = clfile.Int( "Type_ID" );
			autoIndex = (type != Const.ROUND);
		}

		return autoIndex;
	}
	
	private double IndexAngle()
	{
		return clfile.Dbl( "orient" );
	}

	private void Stripper()
	{
		if (m_stripper == 0)
			CondOutput( "G177M55(NORMAL STRIPPER HEIGHT)" );
		else if (m_stripper == 1)
			CondOutput( "G177M54(EXTENDED STRIPPER HEIGHT)" );
		else
			CondOutput( "M56(TOOL CHANGE STRIPPER HEIGHT)" );
	}

	private void ConditionalSlugsDump()
	{
		if (m_hits < m_maxHits)
			return;

		CondOutput( "M20(SLUG DUMP AFTER " + m_hits + " HOLES)" );

		m_hits = 0;
	}

	private String OffsetCode()
	{
		String gcode = "";

		double xs = clfile.Xs() * m_cf;
		double ys = clfile.Ys() * m_cf;


		int type = clfile.Int( "Type_ID" );

		if ( IsPunchTool( type ) )
			gcode = G54.Uncond() + M75.Uncond();
		else if (type == Const.BURNER)
			gcode = G55.Uncond();// + "(PLASMA SEQUENCES FOLLOW)";
		else if (type == Const.DRILL)
			gcode = G56.Uncond() + "(DRILLING SEQUENCES FOLLOW)";
		else if (type == Const.TAP)
			gcode = G56.Uncond() + "(TAPPING SEQUENCES FOLLOW)";
		else if (type == Const.SCRIBE ||
				 type == Const.POWDER_MARK ||
				 type == Const.MARKING)
			gcode = G57.Uncond() + "(MARKING SEQUENCES FOLLOW)";

		return gcode;
	}

	private String PressureCode( int toolNo )
	{
		String mcode = "";

		int type = clfile.Int( "Type_ID" );

		if (type == Const.FORMING)//( IsPunchTool( type ) )
			mcode = M41.Cond();
		else if (type == Const.SCRIBE ||
			 type == Const.POWDER_MARK ||
			 type == Const.MARKING)
			mcode = M40.Cond();

		return mcode;
	}

	private int ToolNo()
	{
		return ( clfile.Int( "NC_Code_Number" ) );
	}

	private int NextToolNo()
	{
		int nextToolNo = (int) Const.UNDEFINED;

		clfile.StatePush();

		while (true)
		{
			if ( clfile.AtEnd() )
				break;

			clfile.Read();

			if (clfile.RecType() == Clfile.eToolChangeEnd)
			{
				nextToolNo = clfile.Int("NC_Code_Number");
				break;
			}
		}

		clfile.StatePop();

		return nextToolNo;
	}

	private String ToolDesc()
	{
		String toolDesc = "";
		String sval = clfile.Str( "Description" ).toUpperCase();
		if (sval.length() > 0)
			toolDesc = sval;
		return toolDesc;
	}
	
	private int TrueTool( int iTool )
	{
		return ((iTool > 400) ? 101 : iTool);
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
		return CNCFileName;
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
			output.Dump( "*" + SeqNum() + block );
	}

	private boolean HaveClamps()
	{
		return (m_clamp[0] != null && m_clamp[1] != null);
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
		CondOutput( G175X.IncrUncond( repoLocation ) );  //AV + "Y-.05" );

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

	private void ClampsInit()
	{
		m_clamp = new SafeZone[2];
		m_clamp[0] = null;
		m_clamp[1] = null;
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
			return avoided;	// early exit (not a nested sheet)
		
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
                                                         
	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Initialization methods
	//

	private void ClassVarsInit()
	{
		String sval;

		// cg.coordinate_mode|combo|Movement|Absolute|Incremental
		//    sval = clfile.Str( "cg.coordinate_mode" );
		//    m_incr = ((sval.compareToIgnoreCase("Incremental") == 0) ? 1 : 0);
		m_incr = false;

		// cg.pierce_delay|combo|Pierce Delay|Off|On
		sval = clfile.Str( "cg.pierce_delay" );
		m_pierce = ((sval.compareToIgnoreCase("On") == 0) ? 1 : 0);

		// cg.slide_movesmall|combo|Small Part Slide|Off|On
		sval = clfile.Str( "cg.slide_movesmall" ).trim();
		m_slidemovesmall = ((sval.compareToIgnoreCase("On") == 0) ? 1 : 0);

		// cg.slide_movelarge|combo|Large Part Slide|Off|On
		sval = clfile.Str( "cg.slide_movelarge" ).trim();
		m_slidemovelarge = ((sval.compareToIgnoreCase("On") == 0) ? 1 : 0);

		// cg.torch_intensity|combo|Torch Intensity|M17|M18|M19
		m_torchCode = clfile.Str( "cg.torch_intensity" );

		// cg.stripper|combo|Stripper|Normal|Extended|Other
		sval = clfile.Str( "cg.stripper" );
		if (sval.compareToIgnoreCase("Normal") == 0)
			m_stripper = 0;
		else if (sval.compareToIgnoreCase("Extended") == 0)
			m_stripper = 1;
		else
			m_stripper = 2;

		// cg.load|combo|Material Loading|Manual|Automatic
		//sval = clfile.Str( "cg.load" );
		//m_load = ((sval.compareToIgnoreCase("Automatic") == 0) ? 1 : 0  );

		// cg.load|combo|Material Loading|Manual|Automatic
		//sval = clfile.Str( "cg.load" );
		m_load = clfile.Str( "cg.load" );       

		// cg.xload|double|Load X|0.0
		// cg.yload|double|Load Y|0.0
		m_xLoad = clfile.Dbl( "cg.xload" );
		m_yLoad = clfile.Dbl( "cg.yload" );
		m_Doff = clfile.Str( "cg.Doff" );           
		m_Amps = clfile.Dbl( "cg.Amps" );

		m_engaged = false;
	}
	
	private void TableVelocity()
	{
		// 0.454 pounds / kilogram
		double factor = (( m_metric ) ? 0.454 : 1.0);
		
		double materialWeight = clfile.Dbl( "MaterialWeight" ) * factor;

		if (materialWeight > 0 && materialWeight < (1000 * factor))
			m_tableVelocity = 1;
		else if (materialWeight >= (1001 * factor) && materialWeight < (1700 * factor))
			m_tableVelocity = 2;
		else if (materialWeight >= (1701 * factor) && materialWeight < (3300 * factor))
			m_tableVelocity = 3;
//		else if (materialWeight >= (1000 * factor))
//			m_tableVelocity = 4;
		else
			m_tableVelocity = 0;

		if (m_tableVelocity >=1 && m_tableVelocity <= 3)
			CondOutput( "G150M6" + m_tableVelocity );
		else if (m_tableVelocity == 0)
			CondOutput( "M00(RAMP RATES CANNOT BE DETERMINED !)" );
		else
			CondOutput( "M00(MACHINE WEIGHT LIMITATION EXCEEDED !)" );
	}

	private int Feedrate()
	{
		return clfile.Int( "feed" );
	}
                                
	private double zReturn()
	{
		// Drill Return elevation (R-plane)
		return (clfile.Dbl( "thickness" ) + 0.5);
	}

	private void SymbolsInit()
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
		
		// For reference:
		//     AddrFmt( addr, nzSign, nzLeadZeros, nzAbscissa, nzDecimal,
		//                nzTrailZeros, nzMantissa, zFormat) 

        if ( m_metric )
		{
			X = new DimAddr(  "X", 5, 1, 4, 1, 1, 3, "0.0" );
			Y = new DimAddr(  "Y", 5, 1, 4, 1, 1, 3, "0.0" );
			Z = new DimAddr(  "Z", 5, 1, 4, 1, 1, 3, "0.0" );
			G175X = new DimAddr(  "G175X", 6, 1, 4, 1, 1, 3, "0" );
			R = new MiscAddr(  "R", 5, 1, 4, 1, 1, 3, "0.0" );
			I = new MiscAddr( "I", 5, 1, 4, 1, 0, 3, "0.0" );
			J = new MiscAddr( "J", 5, 1, 4, 1, 0, 3, "0.0" );
		}
		else
		{
			X = new DimAddr(  "X", 5, 1, 3, 1, 1, 4, "0.0" );
			Y = new DimAddr(  "Y", 5, 1, 3, 1, 1, 4, "0.0" );
			Z = new DimAddr(  "Z", 5, 1, 4, 1, 1, 3, "0.0" );
			G175X = new DimAddr(  "G175X", 6, 1, 3, 1, 1, 4, "0" );
			R = new MiscAddr(  "R", 5, 1, 4, 1, 1, 3, "0.0" );
			I = new MiscAddr( "I", 5, 1, 3, 1, 0, 4, "0.0" );
			J = new MiscAddr( "J", 5, 1, 3, 1, 0, 4, "0.0" );
		}

		N = new MiscAddr( "N", 0, 0, 4, 0, 0, 0, "0" );
		C = new MiscAddr( "C", 0, 0, 3, 0, 0, 2, "0" );
		T = new MiscAddr( "T", 0, 0, 3, 0, 0, 0, "0" );
		D = new MiscAddr( "D", 0, 0, 2, 0, 0, 0, "00" );
		F = new MiscAddr( "F", 0, 0, 5, 1, 1, 2, "0" );
		S = new MiscAddr( "", 0, 0, 2, 0, 0, 0, "0" );
		F2 = new MiscAddr( "#512=", 0, 0, 5, 1, 0, 0, "0" );
		CT = new MiscAddr( " ", 5, 0, 5, 1, 0, 2, "0" );


		UNITS  = new Group( null );
		ABSINC = new Group( null );
		COMP   = new Group( null );
		PRESS  = new Group( null );
		OFFSET = new Group( null );
		STOP   = new Group( null );
		PUNCH  = new Group( null );
		LOAD   = new Group( null );
		PIERCE = new Group( null );
		MOTION = new Group( null );
		LINEAR = new Group( MOTION );
		ARC    = new Group( MOTION );

		G00 = new Symbol( LINEAR, "G00", Clfile.eRapid );
		G01 = new Symbol( LINEAR, "G01", Clfile.eLine );
		G02 = new Symbol( ARC,    "G02", Clfile.eCwArc );
		G03 = new Symbol( ARC,    "G03", Clfile.eCcwArc );

		G54 = new Symbol( OFFSET, "",  0 );	// activate punch offset
		G55 = new Symbol( OFFSET, "",  1 );	// activate torch offset
		G56 = new Symbol( OFFSET, "G56",  2 );	// activate tap offset
		G57 = new Symbol( OFFSET, "G57",  3 );	// activate marking offset

		G20 = new Symbol( UNITS,  "G20",  0 );	// inch
		G21 = new Symbol( UNITS,  "G21",  1 );	// metric

		G40 = new Symbol( COMP,   "G40",  0 );	// off
		G41 = new Symbol( COMP,   "G41",  1 );	// left
		G42 = new Symbol( COMP,   "G42", -1 );	// right
		G80 = new Symbol( CYCLE,  " G80", 80 ); //drill cancel	
		G81 = new Symbol( CYCLE,  " G81", 81 ); //drill


		G90 = new Symbol( ABSINC, "G90",  0 );	// absolute
		G91 = new Symbol( ABSINC, "G91",  1 );	// incremental

		M00 = new Symbol( STOP,   "M00",  0 );	// hard stop
		M01 = new Symbol( STOP,   "M01",  1 );	// optional stop

		M40 = new Symbol( PRESS,  "M40",  0 );	// marking 

		M41 = new Symbol( PRESS,  "M41 (PRESSURE MODE ON)",  1 );	// forming pressure
		M42 = new Symbol( PRESS,  "M42 (PRESSURE MODE OFF)",  2 );	// cancel

		M85 = new Symbol( PRESS,  "M85",  0 );	// disable punching ram (disengage clutch)
		M75 = new Symbol( PRESS,  "M75",  1 );	// enable punching ram
		G70 = new Symbol( PRESS,  "G70",  2 );  // inhibit punch

		M87 = new Symbol( LOAD,   "M87(MANUAL LOAD)", 0 );
		M88 = new Symbol( LOAD,   "M88(AUTO LOAD)",   1 );
		M170 = new Symbol( LOAD,   "M170(AUTO LOAD)",  2 );  

		M15 = new Symbol( PIERCE, "M15(PIERCE DELAY OFF)", 0 );
		M65 = new Symbol( PIERCE, "M65(PIERCE DELAY ON)",  1 );
	}

	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Declarations
	//

	Clfile clfile = null;
	OutSys output = null;

	int m_currToolNo = 0;
	double m_time = 0;
	
	boolean	m_incr		= false;
	boolean	m_metric	= false;
	double m_cf			= 1.;		// Units conversion factor

	String	m_torchCode		= null;
	String	m_load			= null;    
	boolean	m_engaged		= false;
	double	m_xLoad			= 0.0;
	double	m_yLoad			= 0.0;
	double	m_Amps			= 0.0;
	String	m_Doff			= null;

	int		m_tableVelocity	= 0;
	int		m_pierce		= 0;
	int		m_slidemovesmall	= 0;
	int		m_slidemovelarge	= 0;
	int		m_stripper		= 0;
	//int		m_load			= 0;

	static int	m_maxHits	= 100;
	int			m_hits		= 0;

	DimAddr  X = null;
	DimAddr  Y = null;
	DimAddr  Z = null;
	DimAddr G175X = null;
	MiscAddr R = null;
	MiscAddr I = null;
	MiscAddr J = null;
	MiscAddr C = null;
	MiscAddr N = null;
	MiscAddr T = null;
	MiscAddr S = null;
	MiscAddr D = null;
	MiscAddr F = null;
	MiscAddr F2 = null;
	MiscAddr CT = null;       


	Group UNITS  = null;
	Group CYCLE  = null;
	Group ABSINC = null;
	Group COMP   = null;
	Group PRESS  = null;
	Group OFFSET = null;
	Group STOP   = null;
	Group PUNCH  = null;
	Group LOAD   = null;
	Group PIERCE = null;
	Group MOTION = null;
	Group LINEAR = null;
	Group ARC    = null;

	Symbol G00 = null;
	Symbol G01 = null;
	Symbol G02 = null;
	Symbol G03 = null;

	Symbol G54 = null;
	Symbol G55 = null;
	Symbol G56 = null;
	Symbol G57 = null;

	Symbol G20 = null;
	Symbol G21 = null;

	Symbol G40 = null;
	Symbol G41 = null;
	Symbol G42 = null;

	Symbol G80 = null;
	Symbol G81 = null;


	Symbol G90 = null;
	Symbol G91 = null;

	Symbol M00 = null;
	Symbol M01 = null;

	Symbol M40 = null;
	Symbol M41 = null;
	Symbol M42 = null;

	Symbol M75 = null;
	Symbol M85 = null;
	Symbol G70 = null;

	Symbol M87 = null;
	Symbol M88 = null;
	Symbol M170 = null;  

	Symbol M15 = null;
	Symbol M65 = null;

	SafeZone [] m_clamp = null;
}



