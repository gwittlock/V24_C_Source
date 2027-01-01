// mac.station|int|Station#|1

import Weng.System.*;
import Weng.Math.*;
import Weng.Geometry.Point;
import Weng.Modeler.*;

public class NotchesPunch implements WengMacro
{
	private final boolean DEBUG = false;
	
	private final int FALSE  = -1;
	private final int FAILED = -2;
	
	public void main()
	{
		DbProfile dbProfile = null;
		DbEntity dbEntity = null;
		DbTool dbTool = null;
		int count, indx, type;
		int stationNo;
		
		Msg.DiagnosticsEnable( DEBUG );
		
		stationNo = Model.IntGet( "mac.station" );
		dbTool = Model.ToolByStation( stationNo );
		
		if (dbTool == null)
		{
			Msg.Diagnostic( "Can not locate tool having Station# " + stationNo );
			return;  // early exit
		}

		count = Selector.Count();
		for (indx = 0; indx < count; ++indx)
		{
			dbEntity = Selector.Get( indx );

			type = dbEntity.Type();
			
			if (type == Const.PROFILE)
			{
				dbProfile = DbProfile.DbProfile( dbEntity );
				
				CornerNotchesPunch( dbProfile, dbTool );
			}
		}
	}
	
	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Traverses the profile and creates a punching feature at each
	// "inside corner" on a profile having CW winding direction.
	//
	private void CornerNotchesPunch( DbProfile dbProfile, DbTool dbTool )
	{
		DbCurve dbCurveA, dbCurveB;
		UnitVec2d vecA, vecB;
		int count, indxA, indxB, jndx;
		
		if (DEBUG) Msg.Diagnostic( "Entered CornerNotchesPunch()" );
		
		count = dbProfile.Count();
		
		indxA = 0;
		while (indxA < count)
		{
			dbCurveA = DbCurve.DbCurve( dbProfile.Get(indxA) );
			vecA = dbCurveA.EndTan();
			
			if (DEBUG)
			{
				Msg.Diagnostic( "CornerNotchesPunch base curve <" + dbCurveA.Name() + ">" );
			}
			
			if ( IsOrthogonal( vecA ) )
			{
				// We've found a vector that is parallel to either the X or Y axis.

				if (DEBUG) Msg.Diagnostic( "<" + dbCurveA.Name() + "> is orthogonal" );

				indxB = NextOrthogonalLineGet( dbProfile, indxA	);
				if (indxB >= 0)
				{
					dbCurveB = DbCurve.DbCurve( dbProfile.Get(indxB) );

					NotchPunch( dbCurveA, dbCurveB, dbTool );
					
					if (indxA > indxB)
						indxB = -1;
					else
						indxA = indxB + 1;
				}
				else
				{
					++indxA;
				}
			}
			else
			{
				++indxA;
				indxB = indxA;  // compiler fodder
			}
		}
	}

	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Finds the index of the next orthogonal line representing one side
	// of an "interior corner" in a profile having a CW winding direction.
	// In the best case, the returned index will be one greater than the
	// base index.  However, the inside corner may have a "tear" or V-cut,
	// in which case the returned index will be three greater than the
	// base index.
	//
	// Returns one of:
	// 1. A valid index that is greater-than-or-equal-to zero.
	// 2. FALSE -- bad candidate curve found
	// 3. FAILED -- no candidate curve found
	//
	private int NextOrthogonalLineGet( DbProfile dbProfile, int baseIndx )
	{
		DbCurve dbCurveA, dbCurveB;
		UnitVec2d vecA, vecB;
		int count, indx, indxB;
		
		if (DEBUG) Msg.Diagnostic( "Entered NextOrthogonalLineGet()" );
		
		dbCurveA = DbCurve.DbCurve( dbProfile.Get( baseIndx ) );
		vecA = dbCurveA.EndTan();
		
		count = dbProfile.Count();
		indxB = baseIndx;
		
		for (indx = 0; indx < 3; ++indx)
		{
			++indxB;
			if (indxB >= count)
				indxB = 0;  // ASSUMPTION: we've come full circuit on a closed profile.

			dbCurveB = DbCurve.DbCurve( dbProfile.Get( indxB ) );
			vecB = dbCurveB.StartTan();
			
			if (DEBUG)
			{
				Msg.Diagnostic( "trying <" + dbCurveA.Name() + "> and <" + dbCurveB.Name() + ">" );
			}
			
			if ( AreProperlyOrthogonal( vecA, vecB ) )
			{
				if (DEBUG)
				{
					Msg.Diagnostic(
						"<" + dbCurveA.Name() + "> and <"
						+ dbCurveB.Name() + "> are properly orthogonal" );
				}
					
				return (IsValidDelta( count, baseIndx, indxB ) ? indxB : FALSE);
			}
		}
		
		return FAILED;
	}
	
	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Conditionally punches the corner notch based on the intersection of
	// the given curves.  Assumes a CW winding direction.
	//
	private void NotchPunch( DbCurve dbCurveA, DbCurve dbCurveB, DbTool dbTool )
	{
		DbFeature dbFeature;
		DbHole dbHole;
		UnitVec2d vecA;
		UnitVec2d vecB;
		UnitVec2d bisector;
		Point pt;
		double cross, dx, dist;
		double xc, yc, zc;
		
		if (DEBUG) Msg.Diagnostic( "Entered NotchPunch()" );
		
		vecA = dbCurveA.EndTan();
		vecB = dbCurveB.StartTan();
		
		cross = UnitVec2d.Cross( vecA, vecB );
		if (cross > (1. - Const.SMALL))
		{
			// We have CCW winding (inside corner)
			
			bisector = new UnitVec2d(
								((vecB.X() - vecA.X()) / 2),
								((vecB.Y() - vecA.Y()) / 2) );

			dx = dbTool.DoubleGet("width") / 2;  // ASSUMPTION: we have a square tool
			dist = Math.sqrt( 2 * dx * dx );
			
			// Intersect the end of curveA with start of curveB.  This
			// works regardless of whether there is a 'tear' in the corner.
			pt = Solver.Intersect( dbCurveA, true, dbCurveB, false, false );
			
			xc = pt.X() + (dist * bisector.X());
			yc = pt.Y() + (dist * bisector.Y());
			zc = 0.;
			
			dbHole = new DbHole( xc, yc, zc, 1.e-3, 0. );
			dbFeature = new DbFeature( dbTool );
			
			dbFeature.Append( dbHole );
		}
	}
	
	private boolean IsOrthogonal( UnitVec2d vec )
	{
		boolean isOrthogonal = false;
		
		if ((Math.abs( vec.X() ) - 1. ) <= Const.SMALL)
			isOrthogonal = true;
		else if ((Math.abs( vec.Y() ) - 1. ) <= Const.SMALL)
			isOrthogonal = true;

		return isOrthogonal;
	}
	
	private boolean AreProperlyOrthogonal( UnitVec2d vecA, UnitVec2d vecB )
	{
		double cross = UnitVec2d.Cross( vecA, vecB );
		
		if (DEBUG)
		{
			Msg.Diagnostic(
				"   AreProperlyOrthogonal():"
				+ "\n   cross: " + cross
				+ "\n   vecA: " + vecA.X() + "  " + vecA.Y()
				+ "\n   vecB: " + vecB.X() + "  " + vecB.Y() );
		}
		
		// ie. true when CCW winding to "adjacent curve" vectors
		return (cross >= (1. - Const.SMALL));
	}
	
	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// The lines representing an "inside corner" must be either 1 or 3 curves apart.
	//
	private boolean IsValidDelta( int count, int indxA, int indxB )
	{
		int diff = indxB - indxA;
		
		if (diff < 0)
			diff += count;
			
		return (diff == 1 || diff == 3);
	}
}
