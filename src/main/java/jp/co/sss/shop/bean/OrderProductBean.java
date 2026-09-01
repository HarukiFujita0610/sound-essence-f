package jp.co.sss.shop.bean;

/**
 * 注文商品情報クラス
 *
 * @author SystemShared
 */
public class OrderProductBean {

	private ProductBean product;

	private Integer price;
	// ※テーブルpriceからの詰め替え

	//getter,setter

	public ProductBean getProduct() {
		return product;
	}

	public void setProduct(ProductBean product) {
		this.product = product;
	}

	public Integer getPrice() {
		return price;
	}

	public void setPrice(Integer price) {
		this.price = price;
	}



}
