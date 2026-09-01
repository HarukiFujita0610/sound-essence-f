package jp.co.sss.shop.form;

import java.io.Serializable;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 注文情報 氏名・電話番号 変更フォーム(運用管理者、システム管理者用)
 *
 * @author SystemShared
 */
public class OrderUpdateForm implements Serializable {

	/**
	 * 注文ID
	 */
	private Integer id;

	/**
	 * 氏名
	 */
	@NotBlank(message = "{text.notblank.message}")
	@Size(min = 1, max = 30, message = "{text.maxsize.message}")
	private String name;

	/**
	 * 電話番号
	 */
	@NotBlank(message = "{text.notblank.message}")
	@Size(min = 10, max = 11, message = "{text.maxsize.message}")
	@Pattern(regexp = "^[0-9]+$", message = "{userRegist.numberpattern.message}")
	private String phoneNumber;

	/**
	 * 注文IDの取得
	 * @return 注文ID
	 */
	public Integer getId() {
		return id;
	}

	/**
	 * 注文IDのセット
	 * @param id 注文ID
	 */
	public void setId(Integer id) {
		this.id = id;
	}

	/**
	 * 氏名の取得
	 * @return 氏名
	 */
	public String getName() {
		return name;
	}

	/**
	 * 氏名のセット
	 * @param name 氏名
	 */
	public void setName(String name) {
		this.name = name;
	}

	/**
	 * 電話番号の取得
	 * @return 電話番号
	 */
	public String getPhoneNumber() {
		return phoneNumber;
	}

	/**
	 * 電話番号のセット
	 * @param phoneNumber 電話番号
	 */
	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

}
