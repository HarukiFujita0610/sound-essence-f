package jp.co.sss.shop.controller.admin.product;

import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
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
 * 商品管理 登録機能のコントローラクラス
 *
 * @author SystemShared
 */
@Controller
public class AdminProductRegistController {

	/**
	 * サーブレットコンテキスト
	 */
	@Autowired
	ServletContext context;

	/**
	 * カテゴリ情報　リポジトリ
	 */
	@Autowired
	public CategoryRepository categoryRepository;

	/**
	 * 商品情報　リポジトリ
	 */
	@Autowired
	public ProductRepository productRepository;

	/**
	 * 商品カテゴリ紐づけ　リポジトリ
	 */
	@Autowired
	public ProductCategoryRepository productCategoryRepository;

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
	 * 入力画面　表示処理(POST)
	 * 
	 * @return "redirect:/admin/item/regist/input" 入力画面　表示処理
	 */
	@RequestMapping(path = "/admin/item/regist/input", method = RequestMethod.POST)
	public String registInput() {

		//セッションスコープより入力情報を取り出す
		ProductForm productForm = (ProductForm) session.getAttribute("productForm");

		if (productForm == null) {
			//空の入力フォーム情報をセッションに保持 登録ボタンからの遷移
			session.setAttribute("productForm", new ProductForm());

		}

		//登録入力画面　表示処理
		return "redirect:/admin/item/regist/input";

	}

	/**
	 * 入力画面　表示処理(GET)
	 * 
	 * @param model Viewとの値受渡し
	 * @return "admin/item/regist_input" 入力画面　表示
	 */
	@RequestMapping(path = "/admin/item/regist/input", method = RequestMethod.GET)
	public String registInput(Model model) {
		//セッションから入力フォーム情報取得
		ProductForm productForm = (ProductForm) session.getAttribute("productForm");
		if (productForm == null) {
			// セッション情報がない場合、エラー
			return "redirect:/syserror";
		}
		//セッションから入力チェックエラー情報取得
		BindingResult result = (BindingResult) session.getAttribute("result");
		if (result != null) {
			//セッションにエラー情報がある場合、エラー情報をリクエストスコープに設定
			model.addAttribute("org.springframework.validation.BindingResult.productForm", result);
			//セッションからエラー情報を削除
			session.removeAttribute("result");
		}
		// 入力フォーム情報をスコープに設定
		model.addAttribute("productForm", productForm);

		// 入力画面　表示
		return "admin/item/regist_input";

	}

	/**
	 * 登録入力確認処理
	 *
	 * @param form 入力フォーム
	 * @param result 入力値チェックの結果
	 * @return 
	 * 	入力値エラーあり："redirect:/admin/item/regist/input" 入力録画面　表示処理
	 * 	入力値エラーなし："redirect:/admin/item/regist/check" 登録確認画面　表示処理
	 */
	@RequestMapping(path = "/admin/item/regist/check", method = RequestMethod.POST)
	public String registInputCheck(@Valid @ModelAttribute ProductForm form, BindingResult result) {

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

		//直前のセッション情報を取得
		ProductForm lastItemForm = (ProductForm) session.getAttribute("productForm");
		if (lastItemForm == null) {
			// セッション情報が無い場合、エラー
			return "redirect:/syserror";
		}

		//ファイルアップロード処理呼び出す 戻り値 成功時:ファイル名、失敗時:null
		// (カテゴリ等の入力チェックでエラーになった場合でも、選択済みのファイルを
		//  失わないよう、バリデーション結果に関わらず必ず実行する)
		String imageName = upfileService.saveUploadFile(form.getImageFile());
		if (imageName != null) {
			//ファイルアップロードが正常にできた場合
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
			// 音声が入力されなかった場合に、直前に選択されていたファイル名を設定しておく
			form.setTrialSound(lastItemForm.getTrialSound());
		}

		// 製品用音声ファイルのアップロード処理
		String retailSoundName = upfileService.saveUploadFile(form.getRetailSoundFile());
		if (retailSoundName != null) {
			form.setRetailSound(retailSoundName);
		} else {
			form.setRetailSound(lastItemForm.getRetailSound());
		}

		// 音声ファイルはDB上で必須項目のため、未指定の場合は入力画面へ差し戻す
		if (form.getTrialSound() == null) {
			result.rejectValue("trialSoundFile", "NotBlank", "試聴用音声ファイルを選択してください。");
		}
		if (form.getRetailSound() == null) {
			result.rejectValue("retailSoundFile", "NotBlank", "製品用音声ファイルを選択してください。");
		}

		// 入力フォームをセッションに保持(ファイル処理後の状態で保持することで、
		// エラー時も画像・音声の選択内容を保持する)
		session.setAttribute("productForm", form);

		if (result.hasErrors()) {
			// 入力値にエラーがあった場合、エラー情報をセッションに保持
			session.setAttribute("result", result);
			// 登録入力画面　表示処理
			return "redirect:/admin/item/regist/input";
		}

		// 登録確認画面　表示処理
		return "redirect:/admin/item/regist/check";
	}

	/**
	 * 登録確認画面　表示処理
	 *
	 * @param model Viewとの値受渡し
	 * @return "admin/item/regist_check" 登録確認画面表示
	 */
	@RequestMapping(path = "/admin/item/regist/check", method = RequestMethod.GET)
	public String registCheck(Model model) {
		//セッションから入力フォーム情報取得
		ProductForm productForm = (ProductForm) session.getAttribute("productForm");
		if (productForm == null) {
			// セッション情報がない場合、エラー
			return "redirect:/syserror";
		}
		//入力フォーム情報をスコープへ設定
		model.addAttribute("productForm", productForm);

		//登録確認画面　表示処理
		return "admin/item/regist_check";

	}

	/**
	 * 情報登録処理
	 *
	 * @return "redirect:/admin/item/regist/complete" 登録完了画面　表示処理
	 */
	@RequestMapping(path = "/admin/item/regist/complete", method = RequestMethod.POST)
public String registComplete() {

    ProductForm productForm = (ProductForm) session.getAttribute("productForm");
    if (productForm == null) {
        return "redirect:/syserror";
    }
    
    Product product = beanTools.copyItemFormToEntity(productForm);
    product.setDeleteFlag(Constant.NOT_DELETED);
    
    productRepository.save(product); // ← 商品を先に保存(IDを確定させる)
    
    // 選択されたカテゴリを中間テーブルに登録
    List<Integer> categoryIds = productForm.getCategoryIds();
    if (categoryIds != null) {
        for (Integer categoryId : categoryIds) {
            ProductCategory pc = new ProductCategory();
            pc.setProduct(product);
            Category category = categoryRepository.findById(categoryId).orElse(null);
            pc.setCategory(category);
            productCategoryRepository.save(pc);
        }
    }

    session.removeAttribute("productForm");

    return "redirect:/admin/item/regist/complete";
}

	/**
	 * 登録完了画面　表示処理
	 *
	 * @return "admin/item/regist_complete" 登録完了画面　表示
	 */
	@RequestMapping(path = "/admin/item/regist/complete", method = RequestMethod.GET)
	public String registCompleteFinish() {

		//登録完了画面　表示
		return "admin/item/regist_complete";
	}

}
