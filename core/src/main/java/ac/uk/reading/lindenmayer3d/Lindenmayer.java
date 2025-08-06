package ac.uk.reading.lindenmayer3d;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.Stack;
import java.util.function.Consumer;
import java.util.function.Function;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;

public class Lindenmayer {
	protected int MAX_STEPS;
	private int Steps = 0;
	public int age = 0;
	public int biomass = 1;
	public boolean planted;

	protected LTurtle turtle;
	
	protected String axiom;
	protected HashMap<String, ProductionRule> productions;
	protected HashMap<String, Consumer<Object>> controls;
	protected HashMap<String, Object> vars;
	
	protected float LSSegment;
	protected float LSAngle;
	
	private Random rand = new Random();
	
	
	//Resources
	int storedPotassium = 0;
	
	public int getRequiredPotassium() {
		if (Steps == 0) {
			return 1;
		} else {
			return (Steps * 3) + (biomass / 10);
		}
	}
	
	public boolean canGrow () {
		if (Steps == 0)
			return storedPotassium >= 1;
		return storedPotassium >= (Steps * 6) + (biomass / 2) && age >= 6;
	}
	
	public void burn () {
		storedPotassium -= Steps;
	}
	
	public boolean canReproduce() {

		if (this.age > 4 && storedPotassium >= 6 && rand.nextFloat() > 0.5)
				return true;
		else 	return false;
	}
	
	public boolean isMaxAge() {
		return age >= 100;
	}
	
	class ProductionRule {
		class Production {
			public int chance;
			public String product;
			
			Production(String product, int chance){
				this.product = product;
				this.chance	= chance;
			}
		}
		List<Production> productions;
		
		ProductionRule(String product, int chance){
			productions = new ArrayList<Production>();
			addProduction(product, chance);
		}
		
		ProductionRule(String product){
			this(product, 100);
		}
		
		public void addProduction (String product, int chance) {
			productions.add(new Production(product, chance));
		}
		
		public String getProduction() {
			if (productions.size() == 1) {
				return productions.get(0).product;
			}
			
			int choice = rand.nextInt(99);
			int seeked = 0;
			for (int i=0; i<productions.size(); i++) {
				seeked += productions.get(i).chance;
				
				if (seeked >= choice) {
					return productions.get(i).product;
				}
			}
			
			return null;
		}
		
		public void normalise() {
			int normal = productions.size() / 100;
			for (Production product : productions) {
				product.chance = normal;
			}
		}
		
	}
	
	class LSym {
		public final char character;
		private String arg;
		
		public String toString() {
			if (arg != null) {
				return character + "(" + arg + ")";
			} else {
				return character + "";
			}
			
		}
		
		LSym(String str){
			// Get the first character
	        this.character = str.charAt(0);
	        this.arg = null;
	        
	        // Check if there are brackets after the first character
	        if (str.length() > 2 && str.charAt(1) == '(' && str.charAt(str.length() - 1) == ')') {
	            // Extract the contents of the brackets (everything between '(' and ')')
	            arg = str.substring(2, str.length() - 1);
	        }
		}
	}
	
	public Point position;
	Lindenmayer(String axiom, Point position){
		this.position = position;
		this.turtle = new LTurtle(position);
		this.axiom = axiom;
		this.MAX_STEPS = 15;
		this.LSSegment = 0.5f;
		this.LSAngle = (float) (Math.PI / 5);
		
		this.setProductions();
		this.setControls();
	}

	
	Lindenmayer(Point p){
		this("T(x)", p);
	}
	
	Lindenmayer(){
		this("T(x)", new Point(0,0,0));
	}
	
	public void productionsPut(String key, String product, int chance) {
		if (productions.get(key) != null) {
			productions.get(key).addProduction(product, chance);
		} else {
			productions.put(key, new ProductionRule(product, chance));
		}
	}
	
	public void productionsPut(String key, String product) {
		productionsPut(key, product, 100);
	}

	
	public void setProductions () {
		this.productions = new HashMap<String, ProductionRule>();
		
		this.productionsPut("T(x)", "G(x)A(x)$");
		
		this.productionsPut("G(x)", "G(x*1.2)");
		
		this.productionsPut("A(x)", "[+F(x)$] [-F(x)$] T(x)", 50);
		this.productionsPut("A(x)", "[+>>F(x)] [->>F(x)]T(x)", 50);
		
		
		this.productionsPut("F(x)", "F(x) [>F(x*0.8)$] [<F(x*0.8)$] ", 50);
		this.productionsPut("F(x)", "F(x) [/F(x*0.8)$] [\\F(x*0.8)$] ", 50);
		
		
	    

	}
	
	public void setControls() {
		controls = new HashMap<String, Consumer<Object>>();
		
		controls.put("F", (x) -> turtle.draw((float) x));
		controls.put("$", (x) -> turtle.leaf((float) x));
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
		
		//controls.put("I", (x) -> turtle.setColour((int) x));
		//controls.put("Y", (x) -> turtle.setColour((int) x));
		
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
		//vars.put("I", Color.BROWN.toIntBits());
		//vars.put("Y", Color.GREEN.toIntBits());
		
	}
	
	private List<LSym> getSymbols() {
		List<LSym> lsymbols = new ArrayList<LSym>();
		
		int idx = 0;
		StringBuilder current = new StringBuilder();
		boolean hasParentesis = false;
		while (idx < this.axiom.length()) {
			current.append(this.axiom.charAt(idx));
			
			if (idx != this.axiom.length() - 1) {
				if (this.axiom.charAt(idx + 1) == '(') {
					hasParentesis = true;
				}
			}

			if ((hasParentesis && this.axiom.charAt(idx) == ')') || !hasParentesis) {
				lsymbols.add( new LSym(current.toString()) );
				hasParentesis = false;
				current.delete(0, current.length());
			}
			
			idx++;
		}
		
		return lsymbols;
	}
	
	private float calculateFruitSize() {
	    // Example formula: size increases with water and age but has a cap
	    return (storedPotassium / 100) * age;
	}
	
	private float calculateFloatValue (String str_equ) {
		float x = (float) this.vars.get("x");
		str_equ = str_equ.replace("x",  String.valueOf(x));
		
		float result = 1;
		for (String str : str_equ.split("\\*")) {
			result *= Float.parseFloat(str);
		}
		
		return result;
	}
	
	private String getProduction (LSym sym) {
		StringBuilder result = new StringBuilder();
		Set<String> keys = productions.keySet();
		boolean hasRule = false;
		for (String key : keys) {
			if (key.charAt(0) == sym.character) {
				//Rule is defined
				hasRule = true;
				String product = productions.get(key).getProduction();

				float x;
				if (sym.arg != null) {
					x = calculateFloatValue(sym.arg);
					product = product.replace("x", x + "");
				}
				result.append(product);
				break;
			} 
		}
		
		if (!hasRule) {
			result.append(sym.toString());
		}
		
		return result.toString();
	}
	
	public int next () {
		
		if (Steps >= MAX_STEPS) {
			return 0;
		}
		
		List<LSym> syms = getSymbols();
		StringBuilder newAxiom = new StringBuilder();
		
		for (LSym sym : syms){
		    String newSym = getProduction(sym);
		    newAxiom.append(newSym);
		}
		
		this.axiom = newAxiom.toString();
		this.Steps++;
		
		update();
		return 0;
	}
	
	protected float widthModifier = 1.0f;
	
	private void update() {
		//turtle.setWidth( turtle.width * widthModifier );
		
		turtle.begin();
		this.biomass = 0;
		for (LSym sym : getSymbols()) {
			Consumer<Object> command = controls.get(String.valueOf(sym.character));
			if (command != null) {
				
				Object argument = vars.get(String.valueOf(sym.character));
				
				boolean stochastic = false;
				if (sym.character == '+' || sym.character == '-' || sym.character == '/' || sym.character == '\\' || sym.character == '<' || sym.character == '>') {
				    stochastic = true;
				}
				
				if (sym.character == '$')
					this.biomass ++;
				
				if (sym.arg != null) {
					command.accept(calculateFloatValue(sym.arg));
		        } else {
		        	float randomFactor = 1 + (rand.nextFloat() * 0.1f - 0.05f);
		        	
		        	if (stochastic)
		        		command.accept((Object) ((float) argument * randomFactor));
		        	else
		        		command.accept(argument);
		        }
			}
		}
		
		turtle.end();
	}
	
	public int draw() {
		turtle.draw();
		return 0;//turtle.getSize();
	}
	
	
	
	@Override
	public String toString() {
		return axiom;
	}
	
	public void dispose() {
		turtle.dispose();
	}
}
