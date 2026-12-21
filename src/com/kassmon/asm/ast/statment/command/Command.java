package com.kassmon.asm.ast.statment.command;

import com.kassmon.asm.ast.argument.Arg;
import com.kassmon.asm.ast.statment.Statement;

public class Command extends Statement{
	
	private final CommandId type;
	private final Arg left;
	private final Arg right;
	
	public Command(CommandId type, Arg left, Arg right, int line) {
		super(line);
		this.type = type;
		this.left = left;
		this.right = right;
	}
	
	public CommandId getType() {
		return type;
	}
	
	public Arg getLeft() {
		return left;
	}
	
	public Arg getRight() {
		return right;
	}
	
}
