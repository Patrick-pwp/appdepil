package br.com.appdepil.form;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;

public class HoursForm {

	public static class Day {
		private int weekday;
		private boolean closed;
		@DateTimeFormat(pattern = "HH:mm")
		private LocalTime opensAt;
		@DateTimeFormat(pattern = "HH:mm")
		private LocalTime closesAt;
		@DateTimeFormat(pattern = "HH:mm")
		private LocalTime breakStart;
		@DateTimeFormat(pattern = "HH:mm")
		private LocalTime breakEnd;

		public int getWeekday() { return weekday; }
		public void setWeekday(int weekday) { this.weekday = weekday; }
		public boolean isClosed() { return closed; }
		public void setClosed(boolean closed) { this.closed = closed; }
		public LocalTime getOpensAt() { return opensAt; }
		public void setOpensAt(LocalTime opensAt) { this.opensAt = opensAt; }
		public LocalTime getClosesAt() { return closesAt; }
		public void setClosesAt(LocalTime closesAt) { this.closesAt = closesAt; }
		public LocalTime getBreakStart() { return breakStart; }
		public void setBreakStart(LocalTime breakStart) { this.breakStart = breakStart; }
		public LocalTime getBreakEnd() { return breakEnd; }
		public void setBreakEnd(LocalTime breakEnd) { this.breakEnd = breakEnd; }
	}

	private List<Day> days = new ArrayList<>();

	public List<Day> getDays() { return days; }
	public void setDays(List<Day> days) { this.days = days; }
}
