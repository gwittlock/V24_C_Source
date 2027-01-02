
import Weng.System.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.Modeler.*;
import java.util.Vector;


public class GeoReducer implements WengMacro
{
	private final boolean DEBUG = false;

		//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
		// BEGIN -- Inner class definitions.
		//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	
		// Attributed-point (a point having a type).
		// The attributes are:
		// (1) end point
		// (2) CW arc center point
		// (3) CW arc center point
		protected class APoint
		{
			public APoint( Point pt, int attrib )
			{
				m_pt = new Point( pt );
				m_attrib = attrib;
			}
			
			public APoint( APoint apt )
			{
				m_pt = new Point( apt.m_pt );
				m_attrib = apt.m_attrib;
			}
			
			public Point Pt()	{ return m_pt; }
			
			public int Attrib()	{ return m_attrib; }
			
			private Point	m_pt;
			private int		m_attrib;
		}
	
		//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
		// END -- Inner class definitions.
		//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	
	public GeoReducer()
	{
	}
	
	public void main()
	{
		GeoReducer reducer = new GeoReducer();
		
		reducer.ReduceSelected();
	}
	
	public void ReduceSelected()
	{
		// NOTE: A vector is used because of it dynamic length
		// behavior.  This implementation is problematic because
		// it is not type-safe, requiring casting when accessing
		// vector data.  This problem can be overcome with a
		// little effort.
		
		DbProfile	dbProfile;
		int			count, indx;
		
		try
		{
			Msg.DiagnosticsEnable( DEBUG );
			
			count = Selector.Count();
			for (indx =0; indx < count; ++indx)
			{
				dbProfile = DbProfile.DbProfile( Selector.Get(indx) );
				Msg.Diagnostic( "GeoReducer::ReduceSelected() -- dbProfile: " + dbProfile );			
				if (dbProfile != null)
				{				
					ProfileReduce( dbProfile );

				
				}
				
			}
		}
		catch( Exception e )
		{
			ExceptionPrinter.StackTracePrint( e );
			Msg.Display( "GeoReducer failed." );
		}

		Msg.DiagnosticsEnable( false );
	}
	
	private void ProfileReduce( DbProfile dbProfile )
	{
		final double	TOL = 1.e-4;
		
		Vector<APoint>	pts;
		int		indx;
		int		reduction;
		
		reduction = 0;
		
		// Convert the profile to a stream if attributed-points.
		pts = ProfileConvert( dbProfile );
		
		// Reduce the attributed-points.
		if (ColinearPointsReduce( pts, 0, TOL ) == true)
			++reduction;

		// Conditionally handle closed profile with "wrap" condition.
		// This is not the most efficient solution but is is simple :-)
		if ( IsClosed( pts ) )
		{
			indx = pts.size() - 2;
			if ((IsArcCenter( pts, 1 ) == false) &&
				(IsArcCenter( pts, indx ) == false))
			{
				// Because the profile is closed, the first and last
				// points in the stream are coincident.  Effectively
				// move the closure point and reduce again.
				
				pts.remove( 0 );
				pts.add( new APoint( (APoint) pts.get(0) ) );
				if (ColinearPointsReduce( pts, indx-1, TOL ) == true)
					++reduction;
			}
		}

		if (reduction > 0)
			ProfileReplace( dbProfile, pts );
	}

	// Convert the given profile to a vector of attributed points.
	public Vector<APoint> ProfileConvert( DbProfile dbProfile )
	{
		Vector<APoint>	pts;
		DbCurve		dbCurve;
		DbArc		dbArc;
		Point		ptA, ptB;
		APoint		tmp;
		int			count, indx;
		int			type;
		
		pts = null;
		pts = new Vector<APoint>();
		
		ptA = null;
		ptB = null;
		
		//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
		// Extract the curve end points from the profile.
		//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
		
		count = dbProfile.Count();
		for (indx = 0; indx < count; ++indx)
		{
			dbCurve = DbCurve.DbCurve( dbProfile.Get(indx) );
			
			type = dbCurve.Type();

			ptA = dbCurve.StartPt();

			if (pts.size() > 0)
			{
				// Avoid retaining coincident points.
				tmp = (APoint) pts.get( pts.size()-1 );
				
				if (ptB.WithinTol( tmp.Pt(), Const.SMALL) == false)
					pts.add( new APoint( ptA, 1 ) );
			}
			else
			{
				pts.add( new APoint( ptA, 1 ) );
			}			
			
			if (type == Const.ARC)
			{
				dbArc = DbArc.DbArc( dbCurve );
				pts.add( new APoint( dbArc.CenterPt(), ((dbArc.Dir() < 0) ? 2 : 3) ) );
			}
			
			ptB = dbCurve.EndPt();
			pts.add( new APoint( ptB, 1 ) );
		}
		
		return pts;
	}
	
	// Colinear point reduction.
	// indxB is the starting index for the algorithm.
	public boolean ColinearPointsReduce( Vector<APoint> pts, int indxB, double tol )
	{
		Line	trend;
		Point	ptA, ptB;
		int		indxA;
		int		count;
		int		initial_count;
		
		Msg.Diagnostic( "GeoReducer::ColinearPointsReduce() -- started" );			
		
		trend = new Line( 0, 0, 0, 0, 0, 0 );

		initial_count = 0;
		
		// indxB = 0;
		while (true)
		{
			count = pts.size();
			if (initial_count == 0)
				initial_count = count;
			
			// Find the start of a trend of end points.
			indxA = TrendFind( pts, indxB );
			if (indxA >= count)
				break;
				
			indxB = indxA + 1;
			
			ptA = ((APoint) pts.get(indxA)).Pt();
			ptB = ((APoint) pts.get(indxB)).Pt();
			
			// Establish the trend line.
			trend.Assign( ptA, ptB );
			
			// Find a run of colinear points.
			++indxB;
			while (indxB < count)
			{
				if ( IsArcCenter( pts, indxB ) )
					break;
				
				ptB = ((APoint) pts.get(indxB)).Pt();
				
				if (IsColinear( trend, ptB, tol ) == false)
					break;
				
				++indxB;
			}
			
			PointsReduce( pts, indxA, (indxB - 1) );
			indxB = indxA + 1;
		}

		Msg.Diagnostic( "GeoReducer::ColinearPointsReduce() -- succeeded" );
		
		return (count < initial_count);			
	}
	
	// ASSUMPTION: Adjacent points are not coincident.
	private int TrendFind( Vector<APoint> pts, int indxA )
	{
		int	start;
		int	count;
		int	indxB;
		
		start = (int) Const.UNDEFINED;
		
		count = pts.size();
		while (indxA < count)
		{
			indxB = indxA + 1;
			if (indxB >= count)
				break;
			
			if (((APoint) pts.get(indxA)).Attrib() == 1 &&
				((APoint) pts.get(indxB)).Attrib() == 1)
			{
				start = indxA;
				break;
			}
			
			++indxA;
		}
		
		return start;
	}
	
	private boolean IsArcCenter( Vector<APoint> pts, int indx )
	{
		APoint	apt = (APoint) pts.get(indx);
		
		return (apt.Attrib() != 1);
	}
	
	private boolean IsClosed( Vector<APoint> pts )
	{
		Point	ptA;
		Point	ptB;
		int		count;
		
		count = pts.size();
		
		ptA = ((APoint) pts.get(0)).Pt();
		ptB = ((APoint) pts.get(count-1)).Pt();
		
		return ( ptA.WithinTol( ptB, 1.e-4) );
	}
	
	private boolean IsColinear( Line trend, Point pt, double tol )
	{
		Point	ps, pe;
		Point	cpt;	// the closest point on the line
		double	dx, dy;
		double	magSqrd;
		double	dot, u;
		double	dist;
		
		ps = trend.StartPt();
		pe = trend.EndPt();
		
		dx = pe.X() - ps.X();
		dy = pe.Y() - ps.Y();
		
		magSqrd = dx*dx + dy*dy;
		
		dot = (dx * (pt.X() - ps.X())) + (dy * (pt.Y() - ps.Y()));
		
		u = dot / magSqrd;
		
		cpt = new Point( (ps.X() + dx * u), (ps.Y() + dy * u), 0. );
		
		dx = cpt.X() - pt.X();
		dy = cpt.Y() - pt.Y();
		
		dist = Math.sqrt( dx*dx + dy*dy );
		
		return (dist < tol);
	}
	
	private void PointsReduce( Vector<APoint> pts, int indxA, int indxB )
	{
		if ( IsArcCenter( pts, indxB ) )
		{
			// Do nothing.  The search for a run of points
			// must have terminated because of an encounter
			// with an arc center point.
		}
		else
		{
			// Reduce this run of points by eliminating
			// those points that are colinear.
			++indxA;
			while (indxB != indxA)
			{
				pts.remove( indxA );
				--indxB;
			}
		}
	}

	private void ProfileReplace( DbProfile dbProfile, Vector<APoint> pts )
	{
		DbProfile	replacement;
		DbCurve		dbCurve;
		int			count;
		int			indxA;
		int			indxB;
		int			indxC;
		int			attrib;
		int			color;
		
		Msg.Diagnostic( "GeoReducer::ProfileReplace() -- started" );			
		
		color = dbProfile.Color();
		Model.ActiveToolSet( dbProfile.Get(0).Tool() );
		
		dbProfile.Delete();
		replacement = new DbProfile( );
		replacement.Color( color );
		
		
		indxA = 0;
		count = pts.size();
		Msg.Diagnostic( "GeoReducer::ProfileReplace() -- count: " + count );			
		while (indxA < count)
		{
			indxB = indxA + 1;
			if (indxB >= count)
				break;
			
			attrib = ((APoint) pts.get(indxB)).Attrib();
			
			if (attrib == 1)
			{
				dbCurve = new DbLine(
								((APoint) pts.get(indxA)).Pt(),
								((APoint) pts.get(indxB)).Pt() );
				
				indxA = indxB;
			}
			else
			{
				indxC = indxB + 1;
				if (indxC >= count) indxC = 0;

				dbCurve = new DbArc(
								((APoint) pts.get(indxA)).Pt(),
								((APoint) pts.get(indxC)).Pt(),
								((APoint) pts.get(indxB)).Pt(),
								((attrib == 2) ? -1 : 1) );
				
				indxA = indxB + 1;
			}
			
			dbCurve.Color( color );
			replacement.Append( dbCurve );
		}
		
		Msg.Diagnostic( "GeoReducer::ProfileReplace() -- succeeded" );			
	}
	

}

