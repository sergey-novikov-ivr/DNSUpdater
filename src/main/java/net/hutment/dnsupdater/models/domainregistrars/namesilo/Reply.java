package net.hutment.dnsupdater.models.domainregistrars.namesilo;

import java.util.List;

public class Reply {
	
	private Integer code;
	private String detail;
	private String record_id;
	private List<ResourceRecord> resource_record;

	public Integer getCode() {
		return code;
	}

	public void setCode(Integer code) {
		this.code = code;
	}	

	public String getDetail() {
		return detail;
	}

	public void setDetail(String detail) {
		this.detail = detail;
	}

	public String getRecord_id() {
		return record_id;
	}

	public void setRecord_id(String record_id) {
		this.record_id = record_id;
	}

	public List<ResourceRecord> getResource_record() {
		return resource_record;
	}

	public void setResource_record(List<ResourceRecord> resource_record) {
		this.resource_record = resource_record;
	}
	
	
}
