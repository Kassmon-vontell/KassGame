package com.kassmon.asm.parser.statment;

public class Label extends Statement{
	
	private final String name;
	
	public Label(String name, int line) {
		super(line);
		this.name = name;
	}
	
	public String getName() {
		return name;
	}
	
}
