package rri.steering;

import com.badlogic.gdx.ai.steer.Steerable;
import com.badlogic.gdx.ai.steer.SteeringAcceleration;
import com.badlogic.gdx.ai.steer.SteeringBehavior;
import com.badlogic.gdx.ai.utils.Location;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

/**
 * Agent brez fizikalnega pogona. Pospešek iz {@link SteeringBehavior} sam pretvori v hitrost in položaj,
 * enako kot scene2d primer v gdx-ai.
 */
public class SteeringAgent implements Steerable<Vector2>, Location<Vector2> {
    public enum Marker {
        TRIANGLE, TARGET
    }

    public final Vector2 position = new Vector2();
    public final Vector2 linearVelocity = new Vector2();
    public final Color color = new Color(0.35f, 0.72f, 0.95f, 1f);

    public float orientation;
    public float angularVelocity;
    public float boundingRadius = 14f;
    public boolean tagged;
    public boolean independentFacing;
    public boolean wrap;
    public boolean clamp = true;
    public boolean draggable;
    public boolean drawRadius;
    public Marker marker = Marker.TRIANGLE;

    public float maxLinearSpeed = 180f;
    public float maxLinearAcceleration = 400f;
    public float maxAngularSpeed = 5f;
    public float maxAngularAcceleration = 10f;
    public float zeroLinearSpeedThreshold = 0.5f;

    public SteeringBehavior<Vector2> behavior;
    public Runnable afterUpdate;

    private final SteeringAcceleration<Vector2> steering = new SteeringAcceleration<>(new Vector2());

    public void update(float delta, float worldWidth, float worldHeight) {
        if (behavior != null) {
            behavior.calculateSteering(steering);
            steering.linear.limit(getMaxLinearAcceleration());
            float maxAngular = getMaxAngularAcceleration();
            steering.angular = MathUtils.clamp(steering.angular, -maxAngular, maxAngular);
            applySteering(delta);
        }
        if (wrap) {
            position.x = wrap(position.x, worldWidth);
            position.y = wrap(position.y, worldHeight);
        } else if (clamp) {
            clampToWorld(worldWidth, worldHeight);
        }
        if (afterUpdate != null) afterUpdate.run();
    }

    private void applySteering(float time) {
        position.mulAdd(linearVelocity, time);
        linearVelocity.mulAdd(steering.linear, time).limit(getMaxLinearSpeed());

        if (independentFacing) {
            orientation += angularVelocity * time;
            angularVelocity += steering.angular * time;
            float max = getMaxAngularSpeed();
            angularVelocity = MathUtils.clamp(angularVelocity, -max, max);
        } else if (!linearVelocity.isZero(getZeroLinearSpeedThreshold())) {
            orientation = vectorToAngle(linearVelocity);
            angularVelocity = 0f;
        }
    }

    private void clampToWorld(float maxX, float maxY) {
        float r = boundingRadius;
        if (position.x < r) {
            position.x = r;
            if (linearVelocity.x < 0f) linearVelocity.x = 0f;
        } else if (position.x > maxX - r) {
            position.x = maxX - r;
            if (linearVelocity.x > 0f) linearVelocity.x = 0f;
        }
        if (position.y < r) {
            position.y = r;
            if (linearVelocity.y < 0f) linearVelocity.y = 0f;
        } else if (position.y > maxY - r) {
            position.y = maxY - r;
            if (linearVelocity.y > 0f) linearVelocity.y = 0f;
        }
    }

    private static float wrap(float value, float max) {
        if (max <= 0f) return 0f;
        float m = value % max;
        return m < 0f ? m + max : m;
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
    public Vector2 getLinearVelocity() {
        return linearVelocity;
    }

    @Override
    public float getAngularVelocity() {
        return angularVelocity;
    }

    @Override
    public float getBoundingRadius() {
        return boundingRadius;
    }

    @Override
    public boolean isTagged() {
        return tagged;
    }

    @Override
    public void setTagged(boolean tagged) {
        this.tagged = tagged;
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

    @Override
    public float getMaxLinearSpeed() {
        return maxLinearSpeed;
    }

    @Override
    public void setMaxLinearSpeed(float maxLinearSpeed) {
        this.maxLinearSpeed = maxLinearSpeed;
    }

    @Override
    public float getMaxLinearAcceleration() {
        return maxLinearAcceleration;
    }

    @Override
    public void setMaxLinearAcceleration(float maxLinearAcceleration) {
        this.maxLinearAcceleration = maxLinearAcceleration;
    }

    @Override
    public float getMaxAngularSpeed() {
        return maxAngularSpeed;
    }

    @Override
    public void setMaxAngularSpeed(float maxAngularSpeed) {
        this.maxAngularSpeed = maxAngularSpeed;
    }

    @Override
    public float getMaxAngularAcceleration() {
        return maxAngularAcceleration;
    }

    @Override
    public void setMaxAngularAcceleration(float maxAngularAcceleration) {
        this.maxAngularAcceleration = maxAngularAcceleration;
    }

    @Override
    public float getZeroLinearSpeedThreshold() {
        return zeroLinearSpeedThreshold;
    }

    @Override
    public void setZeroLinearSpeedThreshold(float value) {
        this.zeroLinearSpeedThreshold = value;
    }
}
