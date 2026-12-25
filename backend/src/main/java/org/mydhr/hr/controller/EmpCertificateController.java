package org.mydhr.hr.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.mydhr.common.core.domain.PageQuery;
import org.mydhr.common.core.domain.R;
import org.mydhr.common.core.domain.TableDataInfo;
import org.mydhr.common.core.validate.AddGroup;
import org.mydhr.common.core.validate.EditGroup;
import org.mydhr.common.utils.CsvExportUtil;
import org.mydhr.hr.domain.bo.EmpCertificateBo;
import org.mydhr.hr.domain.vo.EmpCertificateVo;
import org.mydhr.hr.service.IEmpCertificateService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

/**
 * 员工技能证书台账控制器
 */
@RestController
@RequestMapping("/hr/certificate")
@RequiredArgsConstructor
public class EmpCertificateController {

    private final IEmpCertificateService certificateService;

    @SaCheckPermission("hr:certificate:list")
    @GetMapping("/list")
    public TableDataInfo<EmpCertificateVo> list(EmpCertificateBo bo, PageQuery pageQuery) {
        return certificateService.queryPageList(bo, pageQuery);
    }

    @SaCheckPermission("hr:certificate:query")
    @GetMapping("/{id}")
    public R<EmpCertificateVo> getInfo(@PathVariable Long id) {
        return R.ok(certificateService.queryById(id));
    }

    @SaCheckPermission("hr:certificate:add")
    @PostMapping
    public R<Long> add(@Validated(AddGroup.class) @RequestBody EmpCertificateBo bo) {
        return R.ok(certificateService.insertByBo(bo));
    }

    @SaCheckPermission("hr:certificate:edit")
    @PutMapping
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody EmpCertificateBo bo) {
        certificateService.updateByBo(bo);
        return R.ok();
    }

    @SaCheckPermission("hr:certificate:remove")
    @DeleteMapping("/{ids}")
    public R<Void> remove(@PathVariable List<Long> ids) {
        certificateService.deleteWithValidByIds(ids);
        return R.ok();
    }

    @SaCheckPermission("hr:certificate:export")
    @PostMapping("/export")
    public void export(@RequestBody(required = false) EmpCertificateBo bo, HttpServletResponse response) throws IOException {
        PageQuery pq = new PageQuery();
        pq.setPageNum(1);
        pq.setPageSize(1000);
        List<EmpCertificateVo> rows = certificateService.queryPageList(bo != null ? bo : new EmpCertificateBo(), pq).getRows();

        List<String> headers = List.of("工号", "持证员工", "所属机构", "证书名称", "证书类别", "证书编号", "发证日期", "到期日期", "证书状态");
        List<List<String>> data = rows.stream().map(r -> List.of(
            safe(r.getEmpNo()), safe(r.getEmpName()), safe(r.getDeptName()),
            safe(r.getCertName()), safe(r.getCertType()), safe(r.getCertNo()),
            safe(r.getIssueDate()), safe(r.getExpireDate()), safe(r.getCertStatus())
        )).toList();

        CsvExportUtil.writeCsv(response, "员工技能证书台账.csv", headers, data);
    }

    private String safe(String v) {
        return v == null ? "" : v;
    }
}
