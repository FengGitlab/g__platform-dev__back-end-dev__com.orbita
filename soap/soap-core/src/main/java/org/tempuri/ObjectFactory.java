
package org.tempuri;

import javax.xml.bind.JAXBElement;
import javax.xml.bind.annotation.XmlElementDecl;
import javax.xml.bind.annotation.XmlRegistry;
import javax.xml.namespace.QName;


/**
 * This object contains factory methods for each 
 * Java content interface and Java element interface 
 * generated in the org.tempuri package. 
 * <p>An ObjectFactory allows you to programatically 
 * construct new instances of the Java representation 
 * for XML content. The Java representation of XML 
 * content can consist of schema derived interfaces 
 * and classes representing the binding of schema 
 * type definitions, element declarations and model 
 * groups.  Factory methods for each of these are 
 * provided in this class.
 * 
 */
@XmlRegistry
public class ObjectFactory {

    private final static QName _POREADYResponsePOREADYResult_QNAME = new QName("http://tempuri.org/", "POREADYResult");
    private final static QName _TrResultTrReport_QNAME = new QName("http://tempuri.org/", "trReport");
    private final static QName _TrTaskQRTrPlanQR_QNAME = new QName("http://tempuri.org/", "trPlanQR");
    private final static QName _REQLISTRequriment_QNAME = new QName("http://tempuri.org/", "requriment");
    private final static QName _TrResultResponseTrResultResult_QNAME = new QName("http://tempuri.org/", "TrResultResult");
    private final static QName _REQLISTResponseREQLISTResult_QNAME = new QName("http://tempuri.org/", "REQLISTResult");
    private final static QName _POREADYPOREADY_QNAME = new QName("http://tempuri.org/", "POREADY");
    private final static QName _TrCancelConfirmTrCancelConfirm_QNAME = new QName("http://tempuri.org/", "trCancelConfirm");
    private final static QName _ReqCancelReqCancel_QNAME = new QName("http://tempuri.org/", "reqCancel");
    private final static QName _L0ImagePdtResponseL0ImagePdtResult_QNAME = new QName("http://tempuri.org/", "L0ImagePdtResult");
    private final static QName _ReqCancelResponseReqCancelResult_QNAME = new QName("http://tempuri.org/", "reqCancelResult");
    private final static QName _L0ImagePdtL0ImagePdt_QNAME = new QName("http://tempuri.org/", "L0ImagePdt");
    private final static QName _TrTaskQRResponseTrTaskQRResult_QNAME = new QName("http://tempuri.org/", "TrTaskQRResult");
    private final static QName _TrCancelConfirmResponseTrCancelConfirmResult_QNAME = new QName("http://tempuri.org/", "TrCancelConfirmResult");

    /**
     * Create a new ObjectFactory that can be used to create new instances of schema derived classes for package: org.tempuri
     * 
     */
    public ObjectFactory() {
    }

    /**
     * Create an instance of {@link TrResult }
     * 
     */
    public TrResult createTrResult() {
        return new TrResult();
    }

    /**
     * Create an instance of {@link POREADY }
     * 
     */
    public POREADY createPOREADY() {
        return new POREADY();
    }

    /**
     * Create an instance of {@link TrTaskQR }
     * 
     */
    public TrTaskQR createTrTaskQR() {
        return new TrTaskQR();
    }

    /**
     * Create an instance of {@link L0ImagePdt }
     * 
     */
    public L0ImagePdt createL0ImagePdt() {
        return new L0ImagePdt();
    }

    /**
     * Create an instance of {@link REQLIST }
     * 
     */
    public REQLIST createREQLIST() {
        return new REQLIST();
    }

    /**
     * Create an instance of {@link L0ImagePdtResponse }
     * 
     */
    public L0ImagePdtResponse createL0ImagePdtResponse() {
        return new L0ImagePdtResponse();
    }

    /**
     * Create an instance of {@link TrResultResponse }
     * 
     */
    public TrResultResponse createTrResultResponse() {
        return new TrResultResponse();
    }

    /**
     * Create an instance of {@link POREADYResponse }
     * 
     */
    public POREADYResponse createPOREADYResponse() {
        return new POREADYResponse();
    }

    /**
     * Create an instance of {@link REQLISTResponse }
     * 
     */
    public REQLISTResponse createREQLISTResponse() {
        return new REQLISTResponse();
    }

    /**
     * Create an instance of {@link ReqCancelResponse }
     * 
     */
    public ReqCancelResponse createReqCancelResponse() {
        return new ReqCancelResponse();
    }

    /**
     * Create an instance of {@link ReqCancel }
     * 
     */
    public ReqCancel createReqCancel() {
        return new ReqCancel();
    }

    /**
     * Create an instance of {@link TrCancelConfirmResponse }
     * 
     */
    public TrCancelConfirmResponse createTrCancelConfirmResponse() {
        return new TrCancelConfirmResponse();
    }

    /**
     * Create an instance of {@link TrCancelConfirm }
     * 
     */
    public TrCancelConfirm createTrCancelConfirm() {
        return new TrCancelConfirm();
    }

    /**
     * Create an instance of {@link TrTaskQRResponse }
     * 
     */
    public TrTaskQRResponse createTrTaskQRResponse() {
        return new TrTaskQRResponse();
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "POREADYResult", scope = POREADYResponse.class)
    public JAXBElement<String> createPOREADYResponsePOREADYResult(String value) {
        return new JAXBElement<String>(_POREADYResponsePOREADYResult_QNAME, String.class, POREADYResponse.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "trReport", scope = TrResult.class)
    public JAXBElement<String> createTrResultTrReport(String value) {
        return new JAXBElement<String>(_TrResultTrReport_QNAME, String.class, TrResult.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "trPlanQR", scope = TrTaskQR.class)
    public JAXBElement<String> createTrTaskQRTrPlanQR(String value) {
        return new JAXBElement<String>(_TrTaskQRTrPlanQR_QNAME, String.class, TrTaskQR.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "requriment", scope = REQLIST.class)
    public JAXBElement<String> createREQLISTRequriment(String value) {
        return new JAXBElement<String>(_REQLISTRequriment_QNAME, String.class, REQLIST.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "TrResultResult", scope = TrResultResponse.class)
    public JAXBElement<String> createTrResultResponseTrResultResult(String value) {
        return new JAXBElement<String>(_TrResultResponseTrResultResult_QNAME, String.class, TrResultResponse.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "REQLISTResult", scope = REQLISTResponse.class)
    public JAXBElement<String> createREQLISTResponseREQLISTResult(String value) {
        return new JAXBElement<String>(_REQLISTResponseREQLISTResult_QNAME, String.class, REQLISTResponse.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "POREADY", scope = POREADY.class)
    public JAXBElement<String> createPOREADYPOREADY(String value) {
        return new JAXBElement<String>(_POREADYPOREADY_QNAME, String.class, POREADY.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "trCancelConfirm", scope = TrCancelConfirm.class)
    public JAXBElement<String> createTrCancelConfirmTrCancelConfirm(String value) {
        return new JAXBElement<String>(_TrCancelConfirmTrCancelConfirm_QNAME, String.class, TrCancelConfirm.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "reqCancel", scope = ReqCancel.class)
    public JAXBElement<String> createReqCancelReqCancel(String value) {
        return new JAXBElement<String>(_ReqCancelReqCancel_QNAME, String.class, ReqCancel.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "L0ImagePdtResult", scope = L0ImagePdtResponse.class)
    public JAXBElement<String> createL0ImagePdtResponseL0ImagePdtResult(String value) {
        return new JAXBElement<String>(_L0ImagePdtResponseL0ImagePdtResult_QNAME, String.class, L0ImagePdtResponse.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "reqCancelResult", scope = ReqCancelResponse.class)
    public JAXBElement<String> createReqCancelResponseReqCancelResult(String value) {
        return new JAXBElement<String>(_ReqCancelResponseReqCancelResult_QNAME, String.class, ReqCancelResponse.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "L0ImagePdt", scope = L0ImagePdt.class)
    public JAXBElement<String> createL0ImagePdtL0ImagePdt(String value) {
        return new JAXBElement<String>(_L0ImagePdtL0ImagePdt_QNAME, String.class, L0ImagePdt.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "TrTaskQRResult", scope = TrTaskQRResponse.class)
    public JAXBElement<String> createTrTaskQRResponseTrTaskQRResult(String value) {
        return new JAXBElement<String>(_TrTaskQRResponseTrTaskQRResult_QNAME, String.class, TrTaskQRResponse.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}}
     * 
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "TrCancelConfirmResult", scope = TrCancelConfirmResponse.class)
    public JAXBElement<String> createTrCancelConfirmResponseTrCancelConfirmResult(String value) {
        return new JAXBElement<String>(_TrCancelConfirmResponseTrCancelConfirmResult_QNAME, String.class, TrCancelConfirmResponse.class, value);
    }

}
