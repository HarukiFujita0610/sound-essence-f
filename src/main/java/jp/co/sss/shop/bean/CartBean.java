package jp.co.sss.shop.bean;

import java.util.List;

/**
 * カート情報Bean
 */
public class CartBean {

	private List<CartProductBean> products;

	//getter
	public List<CartProductBean> getProducts() {
		return products;
	}

	//setter
	public void setProducts(List<CartProductBean> products) {
		this.products = products;
	}

	
}
