package jp.co.sss.shop.form;

import java.io.Serializable;
import java.util.List;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import org.springframework.web.multipart.MultipartFile;

import jp.co.sss.shop.annotation.ItemCheck;

/**
 * 商品情報のフォーム
 *
 * @author SystemShared
 * 
 * TIPS 入力チェックアノテーションのmessage属性に"{messages.propertiesで指定した名前}"と記述することができます。
 * 
 */
@ItemCheck
public class ProductForm implements Serializable {

	/**
	 * 商品ID
	 */
	private Integer id;

	/**
	 * 商品名
	 */
	@NotBlank
	@Size(min = 1, max = 100, message = "{text.maxsize.message}")
	private String name;

	/**
	 * 価格
	 */
	@NotNull
	@Max(9999999)
	private Integer price;


	/**
	 * 商品説明文
	 */
	@Size(min = 0, max = 400, message = "{text.maxsize.message}")
	private String description;

	/**
	 * 商品画像ファイル
	 */
	private MultipartFile imageFile;

	/**
	 * 商品画像ファイル名
	 */
	private String image;

	/**
	 * 試聴用音声ファイル
	 */
	private MultipartFile trialSoundFile;

	/**
	 * 試聴用音声ファイル名
	 */
	private String trialSound;

	/**
	 * 製品用音声ファイル
	 */
	private MultipartFile retailSoundFile;

	/**
	 * 製品用音声ファイル名
	 */
	private String retailSound;

	/**
	 * サンプル楽曲URL(任意入力。未入力、またはhttp(s)://で始まる形式のみ許可)
	 */
	@Size(max = 64, message = "{text.maxsize.message}")
	@Pattern(regexp = "^(https?://.+)?$", message = "{itemForm.sampleUrl.pattern.message}")
	private String sampleUrl;

	/**
	 * BPM(任意入力)
	 */
	@Min(value = 1, message = "{itemForm.bpm.range.message}")
	@Max(value = 999, message = "{itemForm.bpm.range.message}")
	private Integer bpm;

	/**
	 * キー(調)(任意入力)
	 */
	private String keySignature;

	/**
	 * カテゴリID
	 */
	@NotEmpty(message = "{itemForm.category.required.message}")
	private List<Integer> categoryIds;

	/**
	 * カテゴリ名
	 */
	private List<String> categoryNames;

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
	 * 商品単価の取得
	 * @return 商品単価
	 */
	public Integer getPrice() {
		return price;
	}

	/**
	 * 商品単価のセット
	 * @param price 商品単価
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
	 * 画像ファイルの取得
	 * @return 画像ファイル
	 */
	public MultipartFile getImageFile() {
		return imageFile;
	}

	/**
	 * 画像ファイルのセット
	 * @param imageFile 画像ファイル
	 */
	public void setImageFile(MultipartFile imageFile) {
		this.imageFile = imageFile;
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
	 * 試聴用音声ファイルの取得
	 * @return 試聴用音声ファイル
	 */
	public MultipartFile getTrialSoundFile() {
		return trialSoundFile;
	}

	/**
	 * 試聴用音声ファイルのセット
	 * @param trialSoundFile 試聴用音声ファイル
	 */
	public void setTrialSoundFile(MultipartFile trialSoundFile) {
		this.trialSoundFile = trialSoundFile;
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
	 * 製品用音声ファイルの取得
	 * @return 製品用音声ファイル
	 */
	public MultipartFile getRetailSoundFile() {
		return retailSoundFile;
	}

	/**
	 * 製品用音声ファイルのセット
	 * @param retailSoundFile 製品用音声ファイル
	 */
	public void setRetailSoundFile(MultipartFile retailSoundFile) {
		this.retailSoundFile = retailSoundFile;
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
	 * カテゴリIDの取得
	 * @return カテゴリID
	 */
	public List<Integer> getCategoryIds() {
		return categoryIds;
	}

	/**
	 * カテゴリIDのセット
	 * @param categoryId カテゴリID
	 */
	public void setCategoryIds(List<Integer> categoryIds) {
		this.categoryIds = categoryIds;
	}

	/**
	 * カテゴリ名の取得
	 * @return カテゴリ名
	 */
	public List<String> getCategoryNames() {
		return categoryNames;
	}

	/**
	 * カテゴリ名のセット
	 * @param categoryName カテゴリ名
	 */
	public void setCategoryNames(List<String> categoryName) {
		this.categoryNames = categoryName;
	}
}
