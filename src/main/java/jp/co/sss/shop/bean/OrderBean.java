package jp.co.sss.shop.bean;

import java.sql.Date;
import java.util.List;

/**
 * 注文情報クラス
 *
 * @author SystemShared
 */
public class OrderBean {

	private Integer id;

	private List<OrderProductBean> products;

	private String name;

	private String phoneNumber;

	private String payMethod;

	private Integer totalPrice;

	private Date insertDate;

	//getter,setter id
	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	//getter,setter products
	public List<OrderProductBean> getProducts() {
		return products;
	}

	public void setProducts(List<OrderProductBean> products) {
		this.products = products;
	}

	//getter,setter name
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	//getter,setter paymethod
	public String getPayMethod() {
		return payMethod;
	}

	public void setPayMethod(String payMethod) {
		this.payMethod = payMethod;
	}

	//getter,setter insertdate
	public Date getInsertDate() {
		return insertDate;
	}

	public void setInsertDate(Date insertDate) {
		this.insertDate = insertDate;
	}

	//getter,setter phonenumber
	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	//getter,setter totalprice
	public Integer getTotalPrice() {
		return totalPrice;
	}

	public void setTotalPrice(Integer totalPrice) {
		this.totalPrice = totalPrice;
	}

	
	
}
