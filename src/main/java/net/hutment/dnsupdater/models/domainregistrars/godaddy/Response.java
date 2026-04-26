package net.hutment.dnsupdater.models.domainregistrars.godaddy;

import java.util.List;

public class Response {
	
	protected String code;
	protected List<Field> fields;
	protected String message;

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public List<Field> getFields() {
		return fields;
	}

	public void setFields(List<Field> fields) {
		this.fields = fields;
	}

	public static class Field {
      
		protected String code;
		protected String message;
		protected String path;
		protected String pathRelated;

		public String getCode() {
			return code;
		}

		public void setCode(String code) {
			this.code = code;
		}

		public String getMessage() {
			return message;
		}

		public void setMessage(String message) {
			this.message = message;
		}

		public String getPath() {
			return path;
		}

		public void setPath(String path) {
			this.path = path;
		}

		public String getPathRelated() {
			return pathRelated;
		}

		public void setPathRelated(String pathRelated) {
			this.pathRelated = pathRelated;
		}
		
	}
	
}
