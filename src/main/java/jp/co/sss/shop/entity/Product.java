package jp.co.sss.shop.entity;

import java.sql.Date;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

/**
 * 商品情報のエンティティクラス
 *
 * @author NOT_NULL <Fujita Haruki, Ninose Rina>
 */
@Entity
@Table(name = "products")
public class Product {
	/**
	 * 商品ID
	 */
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "products_seq_gen")
	@SequenceGenerator(name = "products_seq_gen", sequenceName = "products_seq", allocationSize = 1)
	private Integer id;

	/**
	 * 商品名
	 */
	@Column
	private String name;

	/**
	 * 価格
	 */
	@Column
	private Integer price;

	/**
	 * 商品説明
	 */
	@Column
	private String description;

	/**
	 * 商品画像ファイル名
	 */
	@Column
	private String image;

	/**
	 * 試聴用音声ファイル名
	 */
	@Column
	private String trialSound;

	/**
	 * 製品用音声ファイル名
	 */
	@Column
	private String retailSound;

	/**
	 * サンプル楽曲URL
	 */
	@Column
	private String sampleUrl;

	/**
	 * ライセンス情報
	 */
	@Column
	private String licenseInfo;

	/**
	 * 総ダウンロード数
	 */
	@Column
	private Integer downloadCount = 0;

	/**
	 * BPM
	 */
	@Column
	private Integer bpm;

	/**
	 * キー(調)
	 */
	@Column(name = "key_signature")
	private String keySignature;

	/**
	 * 削除フラグ
	 */
	@Column(insertable = false)
	private String deleteFlag;

	/**
	 * 登録日付
	 */
	@Column(insertable = false, updatable = false)
	private Date insertDate;

	/**
	 * 更新日付
	 */
	@Column(insertable = false)
	private Date updateDate;

	/**
	 * コンストラクタ
	 */
	public Product() {
	}

	// /**
	//  * コンストラクタ
	//  * @param id 商品ID
	//  * @param name 商品名
	//  * @param description 商品説明
	//  * @param image 画像ファイル名
	//  * @param category_name カテゴリ名
	//  */
	// public Product(String id, String name, String description, String image, String category_name) {
	// 	this.id = id;
	// 	this.name = name;
	// 	this.description = description;
	// 	this.image = image;
	// 	this.category = new Category();
	// 	this.category.setName(category_name);
	// }

	// /**
	//  * コンストラクタ
	//  * @param id 商品ID
	//  * @param name 商品名
	//  * @param price 価格
	//  * @param description 商品説明
	//  * @param image 画像ファイル名
	//  * @param category_name カテゴリ名
	//  */
	// public Product(String id, String name, String price, String description, String image, String category_name) {
	// 	this.id = id;
	// 	this.name = name;
	// 	this.price = price;
	// 	this.description = description;
	// 	this.image = image;
	// 	this.category = new Category();
	// 	this.category.setName(category_name);
	// }

	// /**
	//  * コンストラクタ
	//  * @param id 商品ID
	//  * @param name 商品名
	//  * @param image 画像ファイル名
	//  */
	// public Product(String id, String name, String image) {
	// 	this.id = id;
	// 	this.name = name;
	// 	this.image = image;
	// }

	// /**
	//  * コンストラクタ
	//  * @param id 商品ID
	//  * @param name 商品名
	//  * @param image 画像ファイル名
	//  * @param price 価格
	//  * @param category カテゴリフィールド
	//  */
	// public Product(String id, String name, String image, String price, Category category) {
	// 	this.id = id;
	// 	this.name = name;
	// 	this.image = image;
	// 	this.price = price;

	// 	this.category = category;
	// }

	/**
	 * 商品IDの取得
	 * @return 商品ID
	 */
	public Integer getId() {
		return id;
	}

	/**
	 * 商品IDのセット
	 * @param id 商品ID
	 */
	public void setId(Integer id) {
		this.id = id;
	}

	/**
	 * 商品名の取得
	 * @return 商品名
	 */
	public String getName() {
		return name;
	}

	/**
	 * 商品名のセット
	 * @param name 商品名
	 */
	public void setName(String name) {
		this.name = name;
	}

	/**
	 * 価格の取得
	 * @return 価格
	 */
	public Integer getPrice() {
		return price;
	}

	/**
	 * 価格のセット
	 * @param price 価格
	 */
	public void setPrice(Integer price) {
		this.price = price;
	}

	/**
	 *  商品説明文の取得
	 * @return 商品説明文
	 */
	public String getDescription() {
		return description;
	}

	/**
	 * 商品説明文のセット
	 * @param description 商品説明文
	 */
	public void setDescription(String description) {
		this.description = description;
	}

	/**
	 * 画像ファイル名の取得
	 * @return 画像ファイル名
	 */
	public String getImage() {
		return image;
	}

	/**
	 * 画像ファイル名のセット
	 * @param image 画像ファイル名
	 */
	public void setImage(String image) {
		this.image = image;
	}

	/**
	 * 試聴用音声ファイル名の取得
	 * @return
	 */
	public String getTrialSound() {
		return trialSound;
	}

	/**
	 * 試聴用音声ファイル名のセット
	 * @param trialSound 試聴用音声ファイル名
	 */
	public void setTrialSound(String trialSound) {
		this.trialSound = trialSound;
	}

	/**
	 * 製品用音声ファイル名の取得
	 * @return 製品用音声ファイル名
	 */
	public String getRetailSound() {
		return retailSound;
	}

	/**
	 * 製品用音声ファイル名のセット
	 * @param retailSound 製品用音声ファイル名
	 */
	public void setRetailSound(String retailSound) {
		this.retailSound = retailSound;
	}

	/**
	 * サンプル楽曲URLの取得
	 * @return サンプル楽曲URL
	 */	
	public String getSampleUrl() {
		return sampleUrl;
	}	

	/**
	 * サンプル楽曲URLのセット
	 * @param sampleUrl サンプル楽曲URL
	 */
	public void setSampleUrl(String sampleUrl) {
		this.sampleUrl = sampleUrl;
	}

	/**
	 * ライセンス情報の取得
	 * @return ライセンス情報
	 */
	public String getLicenseInfo() {
		return licenseInfo;
	}

	/**
	 * ライセンス情報のセット
	 * @param licenseInfo ライセンス情報
	 */
	public void setLicenseInfo(String licenseInfo) {
		this.licenseInfo = licenseInfo;
	}

	/**
	 * 総ダウンロード数の取得
	 * @return 総ダウンロード数
	 */
	public Integer getDownloadCount() {
		return downloadCount;
	}

	/**
	 * 総ダウンロード数のセット
	 * @param downloadCount 総ダウンロード数
	 */
	public void setDownloadCount(Integer downloadCount) {
		this.downloadCount = downloadCount;
	}

	/**
	 * BPMの取得
	 * @return BPM
	 */
	public Integer getBpm() {
		return bpm;
	}

	/**
	 * BPMのセット
	 * @param bpm BPM
	 */
	public void setBpm(Integer bpm) {
		this.bpm = bpm;
	}

	/**
	 * キー(調)の取得
	 * @return キー(調)
	 */
	public String getKeySignature() {
		return keySignature;
	}

	/**
	 * キー(調)のセット
	 * @param keySignature キー(調)
	 */
	public void setKeySignature(String keySignature) {
		this.keySignature = keySignature;
	}

	/**
	 * 削除フラグの取得
	 * @return 削除フラグ
	 */
	public String getDeleteFlag() {
		return deleteFlag;
	}

	/**
	 * 削除フラグのセット
	 * @param deleteFlag2 削除フラグ
	 */
	public void setDeleteFlag(String deleteFlag2) {
		this.deleteFlag = deleteFlag2;
	}

	/**
	 * 登録日付の取得
	 * @return 登録日付
	 */
	public Date getInsertDate() {
		return insertDate;
	}

	/**
	 * 登録日付のセット
	 * @param insertDate 登録日付
	 */
	public void setInsertDate(Date insertDate) {
		this.insertDate = insertDate;
	}

	/**
	 * 更新日付の取得
	 * @return 更新日付
	 */
	public Date getUpdateDate() {
		return updateDate;
	}

	/**
	 * 更新日付のセット
	 * @param updateDate 更新日付
	 */
	public void setUpdateDate(Date updateDate) {
		this.updateDate = updateDate;
	}





}