package core;

import java.lang.reflect.Field;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.control.Tooltip;
import javafx.util.Duration;

public class TooltipUltil {

	public static void setTooltipTiming(Tooltip tooltip, int delayTime, int displayTime) {
		try {
			Field fieldBehavior = tooltip.getClass().getDeclaredField("BEHAVIOR");
			fieldBehavior.setAccessible(true);
			Object objBehavior = fieldBehavior.get(tooltip);

			Field fieldTimer = objBehavior.getClass().getDeclaredField("activationTimer");
			fieldTimer.setAccessible(true);
			Timeline objTimer = (Timeline) fieldTimer.get(objBehavior);

			objTimer.getKeyFrames().clear();
			objTimer.getKeyFrames().add(new KeyFrame(new Duration(delayTime)));

			Field fieldHideTimer = objBehavior.getClass().getDeclaredField("hideTimer");
			fieldHideTimer.setAccessible(true);
			Timeline objHideTimer = (Timeline) fieldHideTimer.get(objBehavior);

			objHideTimer.getKeyFrames().clear();
			objHideTimer.getKeyFrames().add(new KeyFrame(new Duration(displayTime)));

		} catch (Exception e) {
			e.printStackTrace();
		}

	}
}