package ac.uk.reading.lindenmayer3d;

public class Point {

	public float x,y,z;
	public boolean isWater;
	
	public Point(float x, float y, float z) {
		this.x = x;
		this.y = y;
		this.z = z;
	}
	
	
	public Point(float x, float y, float z, boolean w) {
		this.x = x;
		this.y = y;
		this.z = z;
		this.isWater = w;
	}
	
	public Point() {
		this(0,0,0);
	}
	
	@Override
	public String toString() {
		return "(" + this.x + ", " + this.y + ", " + this.z + ")";
	}

}
