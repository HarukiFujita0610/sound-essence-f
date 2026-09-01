package jp.co.sss.shop.form;

import java.io.Serializable;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 注文確定 入力フォーム
 *
 * @author SystemShared
 */
public class OrderInputForm implements Serializable {

	/**
	 * 送付先氏名
	 */
	@NotBlank(message = "{text.notblank.message}")
	@Size(min = 1, max = 30, message = "{text.maxsize.message}")
	private String name;

	/**
	 * 送付先電話番号
	 */
	@NotBlank(message = "{text.notblank.message}")
	@Size(min = 10, max = 11, message = "{text.maxsize.message}")
	@Pattern(regexp = "^[0-9]+$", message = "{userRegist.numberpattern.message}")
	private String phoneNumber;

	/**
	 * 支払い方法
	 */
	@NotNull
	private Integer payMethod;

	/**
	 * 送付先氏名の取得
	 * @return 送付先氏名
	 */
	public String getName() {
		return name;
	}

	/**
	 * 送付先氏名のセット
	 * @param name 送付先氏名
	 */
	public void setName(String name) {
		this.name = name;
	}

	/**
	 * 送付先電話番号の取得
	 * @return 送付先電話番号
	 */
	public String getPhoneNumber() {
		return phoneNumber;
	}

	/**
	 * 送付先電話番号のセット
	 * @param phoneNumber 送付先電話番号
	 */
	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	/**
	 * 支払い方法の取得
	 * @return 支払い方法
	 */
	public Integer getPayMethod() {
		return payMethod;
	}

	/**
	 * 支払い方法のセット
	 * @param payMethod 支払い方法
	 */
	public void setPayMethod(Integer payMethod) {
		this.payMethod = payMethod;
	}

}
