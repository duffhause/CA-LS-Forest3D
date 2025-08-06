package ac.uk.reading.lindenmayer3d;

import java.util.HashMap;
import java.util.function.Consumer;

import ac.uk.reading.lindenmayer3d.Lindenmayer.ProductionRule;

public class Tree extends Lindenmayer{
	
	public Tree(Point position) {
		super();
		this.position = position;
		this.turtle = new LTurtle(position);
		this.axiom = axiom;
		this.MAX_STEPS = 7;
		this.LSSegment = 0.5f;
		this.LSAngle = (float) (Math.PI / 5);
		
		this.axiom = "T(x)";
		
		this.productions = new HashMap<String, ProductionRule>();
		this.controls = new HashMap<String, Consumer<Object>>();;
		this.vars = new HashMap<String, Object>();
		
		this.productionsPut("T(x)", "IG(x)F(x)");
		
		this.productionsPut("G(x)", "G(x*1.1)");
		
		this.productionsPut("F(x)", "IF(x) [+F(x*0.8)$] [-F(x*0.8)$] ", 25);
		this.productionsPut("F(x)", "IF(x) [/F(x*0.8)$] [\\F(x*0.8)$] ", 25);
		
		this.productionsPut("F(x)", "IF(x) [>>+F(x*0.8)$] [<-F(x*0.8)$] ", 25);
		this.productionsPut("F(x)", "IF(x) [<</F(x*0.8)$] [>\\F(x*0.8)$] ", 25);
		
		
		controls.put("F", (x) -> turtle.draw((float) x));
		controls.put("$", (x) -> turtle.leaf((float) x));
		controls.put("@", (x) -> turtle.fruit((float) x));
		controls.put("T", (x) -> turtle.draw((float) x));
		controls.put("G", (x) -> turtle.draw((float) x));
		
		controls.put("+", (x) -> turtle.rotZ((float) x));
		controls.put("-", (x) -> turtle.invRotZ((float) x));
		
		controls.put(">", (x) -> turtle.rotY((float) x));
		controls.put("<", (x) -> turtle.invRotY((float) x));
		
		controls.put("/", (x) -> turtle.rotX((float) x));
		controls.put("\\", (x) -> turtle.invRotX((float) x));
		
		controls.put("|", (x) -> turtle.rotZ((float) Math.toRadians(180)));
		
		
		controls.put("[", (x) -> turtle.push());
		controls.put("]", (x) -> turtle.pop());
		
		vars = new HashMap<String, Object>();
		vars.put("F", this.LSSegment);
		vars.put("f", this.LSSegment);
		vars.put("@", this.LSSegment);
		vars.put("x", this.LSSegment);
		vars.put("$", this.LSSegment);
		vars.put("-", this.LSAngle);
		vars.put("+", this.LSAngle);
		vars.put(">", this.LSAngle);
		vars.put("<", this.LSAngle);
		vars.put("\\", this.LSAngle);
		vars.put("/", this.LSAngle);
		vars.put("|", (float) Math.toRadians(180));
	}

}
