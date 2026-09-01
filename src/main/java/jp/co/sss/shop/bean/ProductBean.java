package jp.co.sss.shop.bean;

import java.sql.Date;
import java.util.List;

/**
 * 商品情報クラス
 *
 * @author SystemShared
 */
public class ProductBean {

	/**
	 * 商品ID
	 */
	private Integer id;

	/**
	 * 商品名
	 */
	private String name;

	/**
	 * 価格
	 */
	private Integer price;

	/**
	 * 商品説明
	 */
	private String description;

	/**
	 * カテゴリ情報(リスト型)
	 */
	private List<Integer> categoryIds;

	/**
	 * カテゴリ名(リスト型)
 	*/
	private List<String> categoryNames;
	

	/**
	 * 商品画像ファイル名
	 */
	private String image;

	/**
	 * 試聴用音声ファイル名
	 */
	private String trialSound;

	/**
	 * 製品用音声ファイル名
	 */
	private String retailSound;

	/**
	 * サンプル楽曲URL
	 */
	private String sampleUrl;

	/**
	 * ライセンス情報
	 */
	private String licenseInfo;

	/**
	 * 総ダウンロード数
	 */
	private Integer downloadCount;

	/**
	 * BPM
	 */
	private Integer bpm;

	/**
	 * キー(調)
	 */
	private String keySignature;

	/**
	 * 削除フラグ
	 */
	private String deleteFlag;

	/**
	 * 登録日付
	 */
	private Date insertDate;

	/**
	 * 更新日付
	 */
	private Date updateDate;

	/**
	 * 新着4商品に該当するかどうか(一覧画面のNEW!バッジ表示用)
	 */
	private boolean newItem;

	/**
	 * 商品ID取得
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
	 * 価格
	 * @return 価格
	 */
	public Integer getPrice() {
		return price;
	}

	private Boolean isFavorite;

	/**
	 * 価格のセット
	 * @param price 価格
	 */
	public void setPrice(Integer price) {
		this.price = price;
	}

	/**
	 * 商品の説明文の取得
	 * @return 商品の説明文
	 */
	public String getDescription() {
		return description;
	}

	/**
	 * 商品の説明文のセット
	 * @param description 商品の説明文
	 */
	public void setDescription(String description) {
		this.description = description;
	}

	/**
	 * カテゴリリストの取得
	 * @return　カテゴリリスト
	 */
	public List<Integer> getCategoryIds() {
	return categoryIds;
	}

	/**
	 * カテゴリリストのセット
	 * @param categoryIds
	 */
	public void setCategoryIds(List<Integer> categoryIds) {
		this.categoryIds = categoryIds;
	}

	/**
	 * カテゴリ名取得
	 * @return カテゴリ名リスト
	 */
	public List<String> getCategoryNames() {
		return categoryNames;
	}

	/**
	 * カテゴリ名設定
	 * @param categoryNames カテゴリ名リスト
	 */
	public void setCategoryNames(List<String> categoryNames) {
		this.categoryNames = categoryNames;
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
	 * @return 試聴用音声ファイル名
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
	 * @param deleteFlag 削除フラグ
	 */
	public void setDeleteFlag(String deleteFlag) {
		this.deleteFlag = deleteFlag;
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
	 *更新日付の取得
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

	/**
	 * お気に入り追加情報の取得
	 * @return　お気に入り追加情報
	 */
	public Boolean getIsFavorite() {
	return isFavorite;
	}

	/**
	 * お気に入り追加情報の取得
	 * @param isFavorite お気に入り情報
	 */
	public void setIsFavorite(Boolean isFavorite) {
		this.isFavorite = isFavorite;
	}

	/**
	 * 新着4商品に該当するかどうかの取得
	 * @return 新着4商品に該当するかどうか
	 */
	public boolean isNewItem() {
		return newItem;
	}

	/**
	 * 新着4商品に該当するかどうかのセット
	 * @param newItem 新着4商品に該当するかどうか
	 */
	public void setNewItem(boolean newItem) {
		this.newItem = newItem;
	}

}
