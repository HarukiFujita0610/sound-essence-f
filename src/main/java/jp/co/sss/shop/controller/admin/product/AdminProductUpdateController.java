package jp.co.sss.shop.controller.admin.product;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import jp.co.sss.shop.entity.Category;
import jp.co.sss.shop.entity.Product;
import jp.co.sss.shop.entity.ProductCategory;
import jp.co.sss.shop.form.ProductForm;
import jp.co.sss.shop.repository.CategoryRepository;
import jp.co.sss.shop.repository.ProductCategoryRepository;
import jp.co.sss.shop.repository.ProductRepository;
import jp.co.sss.shop.service.BeanTools;
import jp.co.sss.shop.service.UploadFileService;
import jp.co.sss.shop.util.Constant;

/**
 * 商品管理 変更機能のコントローラクラス
 *
 * @author SystemShared
 */
@Controller
public class AdminProductUpdateController {

	/**
	 * 商品情報
	 */
	@Autowired
	ProductRepository itemRepository;

	/**
	 * カテゴリ情報
	 */
	@Autowired
	CategoryRepository categoryRepository;

	/**
	 * 商品カテゴリ紐づけ　リポジトリ
	 */
	@Autowired
	ProductCategoryRepository productCategoryRepository;

	/**
	 * セッション
	 */
	@Autowired
	HttpSession session;

	/**
	 * ファイルアップロードサービス
	 */
	@Autowired
	UploadFileService upfileService;

	/**
	 * Entity、Form、Bean間のデータコピーサービス
	 */
	@Autowired
	BeanTools beanTools;

	/**
	 * 変更入力画面　初期表示処理(POST)
	 * 
	 * @param id 変更対象ID
	 * @return "redirect:/admin/item/update/input" 変更入力画面　表示処理
	 */
	@RequestMapping(path = "/admin/item/update/input/{id}", method = RequestMethod.POST)
	public String updateInputInit(@PathVariable Integer id) {

		//セッションスコープより入力情報を取り出す
		ProductForm itemForm = (ProductForm) session.getAttribute("itemForm");

		if (itemForm == null) {
			// セッション情報がない場合、詳細画面からの遷移と判断し初期値を準備

			// 変更対象の情報を取得
			Product Product = itemRepository.findByIdAndDeleteFlag(id, Constant.NOT_DELETED);

			if (Product == null) {
				// 対象が無い場合、エラー
				return "redirect:/syserror";
			}

			// 初期表示用フォーム情報の生成しIDで取得した値を入力フォーム情報としてセット
			itemForm = beanTools.copyEntityToProductForm(Product);
			//変更入力フォームをセッションに保持
			session.setAttribute("itemForm", itemForm);
		}

		// 変更入力画面　表示処理
		return "redirect:/admin/item/update/input";

	}

	/**
	 * 変更入力画面　表示処理(GET)
	 *
	 * @param model Viewとの値受渡し
	 * @return "admin/item/update_input" 変更入力画面 表示
	 */
	@RequestMapping(path = "/admin/item/update/input", method = RequestMethod.GET)
	public String updateInput(Model model) {

		//セッションから入力フォーム表示情報取得
		ProductForm itemForm = (ProductForm) session.getAttribute("itemForm");
		if (itemForm == null) {
			// セッション情報がない場合、エラー
			return "redirect:/syserror";
		}

		BindingResult result = (BindingResult) session.getAttribute("result");
		if (result != null) {
			//セッションにエラー情報がある場合、エラー情報をリクエストスコープに設定
			model.addAttribute("org.springframework.validation.BindingResult.itemForm", result);
			// セッションのエラー情報を削除
			session.removeAttribute("result");
		}

		model.addAttribute("itemForm", itemForm);

		// 変更入力画面　表示
		return "admin/item/update_input";

	}

	/**
	 * 変更入力確認処理
	 *
	 * @param form 入力フォーム
	 * @param result 入力チェック結果
	 * @return 
	 *   入力値エラーあり："redirect:/admin/item/update/input" 変更入力画面　表示処理 
	 *   入力値エラーなし："redirect:/admin/item/update/check" 変更確認画面　表示処理
	 */
	@RequestMapping(path = "/admin/item/update/check", method = RequestMethod.POST)
	public String updateInputCheck(@Valid @ModelAttribute ProductForm form, BindingResult result) {

		//直前のセッション情報を取得
		ProductForm lastItemForm = (ProductForm) session.getAttribute("itemForm");
		if (lastItemForm == null) {
			// セッション情報が無い場合、エラー
			return "redirect:/syserror";
		}

		//ファイルアップロード処理呼び出す 戻り値 成功時:ファイル名、失敗時:null
		// (入力チェックでエラーになった場合でも、選択済みのファイルを失わないよう、
		//  バリデーション結果に関わらず必ず実行する)
		String imageName = upfileService.saveUploadFile(form.getImageFile());
		if (imageName != null) {

			// 一時的にアップロードしたファイルの名前をFormクラスにセット
			form.setImage(imageName);
		} else {
			// イメージが入力されなかった場合に、直前に登録されていたイメージファイルを設定しておく
			form.setImage(lastItemForm.getImage());
		}

		// 試聴用音声ファイルのアップロード処理
		String trialSoundName = upfileService.saveUploadFile(form.getTrialSoundFile());
		if (trialSoundName != null) {
			form.setTrialSound(trialSoundName);
		} else {
			// 音声が入力されなかった場合は、変更前の音声ファイルを引き継ぐ
			form.setTrialSound(lastItemForm.getTrialSound());
		}

		// 製品用音声ファイルのアップロード処理
		String retailSoundName = upfileService.saveUploadFile(form.getRetailSoundFile());
		if (retailSoundName != null) {
			form.setRetailSound(retailSoundName);
		} else {
			form.setRetailSound(lastItemForm.getRetailSound());
		}


		// 選択したカテゴリの名前をFormクラスにセット
		if (form.getCategoryIds() != null && !form.getCategoryIds().isEmpty()) {
			List<String> categoryNames = new ArrayList<>();
			for (Integer categoryId : form.getCategoryIds()) {
				Category category = categoryRepository.findById(categoryId).orElse(null);
				if (category != null) {
					categoryNames.add(category.getName());
				}
			}
			form.setCategoryNames(categoryNames);
		}

		// 入力された情報をセッションに保持(ファイル処理後の状態で保持することで、
		// エラー時も画像・音声の選択内容を保持する)
		session.setAttribute("itemForm", form);

		if (result.hasErrors()) {
			// 入力値にエラーがあった場合、エラー情報をセッションに保持し、変更入力画面を表示
			session.setAttribute("result", result);
			return "redirect:/admin/item/update/input";
		}

		// 変更入力確認画面　表示処理
		return "redirect:/admin/item/update/check";
	}

	/**
	 * 変更確認画面　表示処理
	 *
	 * @param model Viewとの値受渡し
	 * @return "admin/item/update_check" 確認画面表示
	 */
	@RequestMapping(path = "/admin/item/update/check", method = RequestMethod.GET)
	public String updateCheck(Model model) {
		//セッションから情報取得
		ProductForm itemForm = (ProductForm) session.getAttribute("itemForm");
		if (itemForm == null) {
			// セッション情報が無い場合、エラー
			return "redirect:/syserror";
		}

		model.addAttribute("itemForm", itemForm);

		// 変更確認画面　表示
		return "admin/item/update_check";

	}

	/**
	 * 変更登録、完了画面表示処理
	 * 
	 * @return "redirect:/admin/item/update/complete" 変更完了画面　表示
	 */
	@RequestMapping(path = "/admin/item/update/complete", method = RequestMethod.POST)
	public String updateComplete() {

		//セッション保持情報から入力値再取得
		ProductForm itemForm = (ProductForm) session.getAttribute("itemForm");
		if (itemForm == null) {
			// セッション情報が無い場合、エラー
			return "redirect:/syserror";
		}

		// 変更対象の情報を取得
		Product product = itemRepository.findByIdAndDeleteFlag(itemForm.getId(), Constant.NOT_DELETED);

		if (product == null) {
			// 対象が無い場合、エラー
			return "redirect:/syserror";
		}
		// 入力値以外の情報を一時退避
		String deleteFlag = product.getDeleteFlag();
		Date insertDate = product.getInsertDate();

		// 入力フォーム情報を、取得済みの変更対象エンティティに上書きコピーする
		// (新規インスタンスを生成すると、フォームに存在しない項目が失われるため)
		BeanUtils.copyProperties(itemForm, product);

		// 入力値以外の情報をエンティティに設定
		product.setDeleteFlag(deleteFlag);
		product.setInsertDate(insertDate);

		// 商品情報を保存
		itemRepository.save(product);

		// 商品とカテゴリの紐づけを、入力された内容で作り直す
		List<ProductCategory> currentProductCategories = productCategoryRepository.findByProduct(product);
		productCategoryRepository.deleteAll(currentProductCategories);

		List<Integer> categoryIds = itemForm.getCategoryIds();
		if (categoryIds != null) {
			for (Integer categoryId : categoryIds) {
				Category category = categoryRepository.findById(categoryId).orElse(null);
				if (category != null) {
					ProductCategory productCategory = new ProductCategory();
					productCategory.setProduct(product);
					productCategory.setCategory(category);
					productCategoryRepository.save(productCategory);
				}
			}
		}

		//セッション情報の削除
		session.removeAttribute("itemForm");

		// 変更完了画面　表示処理
		//二重送信対策のためリダイレクトを行う
		return "redirect:/admin/item/update/complete";
	}

	/**
	 * 変更完了画面　表示
	 * 
	 * @return "admin/item/update_complete"
	 */
	@RequestMapping(path = "/admin/item/update/complete", method = RequestMethod.GET)
	public String updateCompleteFinish() {
		return "admin/item/update_complete";
	}

}
