package org.mydhr.hr.service;

import org.mydhr.common.core.domain.PageQuery;
import org.mydhr.common.core.domain.TableDataInfo;
import org.mydhr.hr.domain.bo.EmpCertificateBo;
import org.mydhr.hr.domain.vo.EmpCertificateVo;

import java.util.List;

public interface IEmpCertificateService {

    TableDataInfo<EmpCertificateVo> queryPageList(EmpCertificateBo bo, PageQuery pageQuery);

    EmpCertificateVo queryById(Long id);

    Long insertByBo(EmpCertificateBo bo);

    void updateByBo(EmpCertificateBo bo);

    void deleteWithValidByIds(List<Long> ids);
}
