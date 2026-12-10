package gui.ava.html.imagemap;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class ElementBoxTest {

	private static ElementBox box(int left, int top, int width, int height) {
		return new ElementBox(null, left, top, width, height);
	}

	private final ElementBox outer = box(100, 50, 200, 200); // x 100..300, y 50..250

	@Test
	public void boxInsideIsContained() {
		Assertions.assertTrue(box(120, 80, 50, 50).containedIn(outer));
	}

	@Test
	public void identicalBoxIsContained() {
		Assertions.assertTrue(box(100, 50, 200, 200).containedIn(outer));
	}

	/** The old code compared left with the other's top, so a box left of the other could count as contained. */
	@Test
	public void boxLeftOfTheOtherIsNotContained() {
		Assertions.assertFalse(box(60, 80, 30, 50).containedIn(outer));   // left 60 < 100, but 60 >= other.top 50
		Assertions.assertFalse(box(90, 110, 100, 50).containedIn(outer)); // left 90 < 100, but 90 >= other.top 50
	}

	/** ...and the reverse: a box inside the other was rejected when its left was below the other's top. */
	@Test
	public void boxInsideIsContainedEvenWhenItsLeftIsBelowTheOthersTop() {
		final ElementBox other = box(10, 100, 40, 40);   // x 10..50, y 100..140
		Assertions.assertTrue(box(20, 110, 10, 10).containedIn(other)); // left 20 >= 10, but 20 < other.top 100
	}

	@Test
	public void boxAboveBelowOrRightOfTheOtherIsNotContained() {
		Assertions.assertFalse(box(120, 30, 50, 50).containedIn(outer));   // starts above
		Assertions.assertFalse(box(120, 80, 50, 200).containedIn(outer));  // ends below
		Assertions.assertFalse(box(120, 80, 250, 50).containedIn(outer));  // ends right
	}

	@Test
	public void containedInAnyOfCollection() {
		final ElementBox far = box(1000, 1000, 10, 10);
		Assertions.assertTrue(box(120, 80, 50, 50).containedIn(List.of(far, outer)));
		Assertions.assertFalse(box(120, 80, 50, 50).containedIn(List.of(far)));
	}

}
