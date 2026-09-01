package jp.co.sss.shop.service;

import java.util.List;

import org.springframework.stereotype.Service;

import jp.co.sss.shop.bean.OrderProductBean;
import jp.co.sss.shop.entity.OrderProduct;

/**
 * 料金計算用クラス
 *
 * @author System Shared
 */
@Service
public class PriceCalc {
	/**
	 * 小計から注文した商品の合計金額を計算
	 *
	 * @param list
	 *            注文した商品情報
	 * @return 合計金額
	 */
	public int orderItemBeanPriceTotalUseSubtotal(List<OrderProductBean> list) {
		int total = 0;

		for (OrderProductBean bean : list) {
		}

		return total;
	}

	/**
	 * 単価と注文した商品の合計金額を計算
	 *
	 * @param list
	 *            注文した商品情報
	 * @return 合計金額
	 */
	public int orderItemBeanPriceTotal(List<OrderProductBean> list) {
		int total = 0;

		for (OrderProductBean orderProductBean : list) {
			total = total + (orderProductBean.getPrice());
		}

		return total;
	}

	/**
	 * 注文時の単価と商品個数の合計金額を計算
	 *
	 * @param list
	 *            注文した商品情報
	 * @return 合計金額
	 */
	public int orderItemPriceTotal(List<OrderProduct> list) {
		int total = 0;

		for (OrderProduct orderProduct : list) {
			total = total + orderProduct.getPrice();
		}

		return total;
	}
}
