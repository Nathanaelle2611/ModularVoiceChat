package fr.nathanaelle2611.modularvoicechat.audio.api;

public interface NoExceptionCloseable extends AutoCloseable {
	
	@Override
	void close();
	
}
