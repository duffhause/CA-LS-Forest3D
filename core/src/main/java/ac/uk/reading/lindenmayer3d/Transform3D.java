package ac.uk.reading.lindenmayer3d;

import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Quaternion;
import com.badlogic.gdx.math.Vector3;

public class Transform3D {
    public Vector3 position = new Vector3();
    public Quaternion rotation = new Quaternion();
    public Vector3 scale = new Vector3(1, 1, 1);

    public Matrix4 toMatrix4() {
        return new Matrix4().set(position, rotation, scale);
    }

    public void rotate(Vector3 axis, float angleDegrees) {
        rotation.mul(new Quaternion(axis, angleDegrees));
    }

    public Transform3D cpy() {
        Transform3D t = new Transform3D();
        t.position.set(this.position);
        t.rotation.set(this.rotation);
        t.scale.set(this.scale);
        return t;
    }
}
