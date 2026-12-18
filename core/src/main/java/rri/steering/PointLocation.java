package rri.steering;

import com.badlogic.gdx.ai.utils.Location;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

/** Točka v ravnini, ki jo lahko steering vedenja uporabljajo kot cilj. */
public class PointLocation implements Location<Vector2> {
    public final Vector2 position = new Vector2();
    public final Color color = new Color(0.95f, 0.85f, 0.35f, 1f);
    public float orientation;

    public PointLocation set(float x, float y) {
        position.set(x, y);
        return this;
    }

    @Override
    public Vector2 getPosition() {
        return position;
    }

    @Override
    public float getOrientation() {
        return orientation;
    }

    @Override
    public void setOrientation(float orientation) {
        this.orientation = orientation;
    }

    @Override
    public Location<Vector2> newLocation() {
        return new PointLocation();
    }

    @Override
    public float vectorToAngle(Vector2 vector) {
        return vector.angleRad();
    }

    @Override
    public Vector2 angleToVector(Vector2 outVector, float angle) {
        return outVector.set(MathUtils.cos(angle), MathUtils.sin(angle));
    }
}
